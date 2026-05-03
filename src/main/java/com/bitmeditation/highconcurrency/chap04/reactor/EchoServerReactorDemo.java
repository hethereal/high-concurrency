package com.bitmeditation.highconcurrency.chap04.reactor;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;

@Slf4j
public class EchoServerReactorDemo implements Runnable {
    // NIO选择器：多路复用器
    private final Selector selector;
    // 服务器通道
    private final ServerSocketChannel serverSocketChannel;

    public static void main(String[] args) throws IOException {
        new Thread(new EchoServerReactorDemo(8080)).start();
        log.debug("启动服务器，监听端口：8080");
    }


    /**
     * 初始化Reactor：绑定端口、创建多路复用器、注册Accept事件
     */
    public EchoServerReactorDemo(int port) throws IOException {
        selector = Selector.open();
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.socket().bind(new InetSocketAddress(port));
        serverSocketChannel.configureBlocking(false);
        // 向Selector注册 连接接受事件 并附加Acceptor处理器
        SelectionKey acceptKey = serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        // 给key绑定处理器：新连接到来时，由Acceptor处理
        acceptKey.attach(new Acceptor());
    }

    /**
     * Reactor主循环，事件分发核心
     */
    @Override
    public void run() {
        try {
            while (!Thread.interrupted()) {
                // 阻塞等待IO事件就绪
                selector.select();
                // 获取所有就绪的事件键集合
                Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
                while (iterator.hasNext()) {
                    // 分发事件：执行对应的处理器逻辑
                    dispatch(iterator.next());
                    //移除已处理的事件，避免重复处理
                    iterator.remove();
                }
            }
        } catch (IOException e) {
            log.error("", e);
        }
    }

    /**
     * 事件分发：调用SelectionKey绑定的处理器
     */
    private void dispatch(SelectionKey key) {
        // 获取key绑定的处理器（Acceptor、Handler）
        Runnable runnable = (Runnable) key.attachment();
        if (runnable != null) {
            // 单线程执行处理器
            runnable.run();
        }
    }

    /**
     * Acceptor：专门处理新连接接受的处理器
     */
    private class Acceptor implements Runnable {
        @Override
        public void run() {
            try {
                // 接受新客户端连接
                SocketChannel clientChannel = serverSocketChannel.accept();
                if (clientChannel != null) {
                    // 创建IO读写处理器，绑定到客户端通道
                    new Handler(selector, clientChannel);
                }
            } catch (IOException e) {
                log.error("", e);
            }
        }
    }

    /**
     * Handler：处理IO读写事件的处理器
     */
    private static class Handler implements Runnable {
        private static final int MAX_IN = 1024;
        private static final int MAX_OUT = 1024;
        private final SocketChannel clientChannel;
        private final SelectionKey selectionKey;
        private final ByteBuffer input = ByteBuffer.allocate(MAX_IN);
        private final ByteBuffer output = ByteBuffer.allocate(MAX_OUT);
        // 状态：0=读就绪；1=写就绪
        private int state = 0;
        Handler(Selector selector, SocketChannel channel) throws IOException {
            this.clientChannel = channel;
            clientChannel.configureBlocking(false);
            // 注册读事件
            selectionKey = clientChannel.register(selector, SelectionKey.OP_READ);
            // 绑定当前Handler作为处理器
            selectionKey.attach(this);
            // 唤醒Selector，立即生效新注册
            selector.wakeup();
        }

        /**
         * 处理读写事件（单线程执行）
         */
        @Override
        public void run() {
            try {
                if (state == 0) {
                    read();
                } else {
                    write();
                }
            } catch (IOException e) {
                log.error("", e);
            }
        }

        /**
         * 读取客户端数据
         */
        private void read() throws IOException {
            input.clear();
            clientChannel.read(input);
            process(input);
            // 切换为写状态，准备回写数据
            state = 1;
            // 注册写事件
            selectionKey.interestOps(SelectionKey.OP_WRITE);
        }

        /**
         * 向客户端回写数据
         */
        private void write() throws IOException {
            output.flip();
            clientChannel.write(output);
            // 切换为读状态
            state = 0;
            // 注册读事件
            selectionKey.interestOps(SelectionKey.OP_READ);
        }

        /**
         * 业务逻辑处理
         */
        private void process(ByteBuffer input) {
            // 模拟处理数据
            log.debug("处理数据：{}", new String(input.array()));
            input.flip();
            output.clear();
            output.put(input);
        }

        /**
         * 关闭连接
         */
        private void close() {
            try {
                selectionKey.cancel();
                clientChannel.close();
            } catch (IOException e) {
                log.error("", e);
            }
        }
    }
}
