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
public class SingleThreadReactorServer {
    private static final int SERVER_PORT = 8888;
    // NIO 多路复用器（核心）
    private final Selector selector;
    // 服务器监听通道
    private final ServerSocketChannel serverSocketChannel;


    public static void main(String[] args) throws IOException {
        new SingleThreadReactorServer().start();
    }

    /**
     * 初始化Reactor服务端
     * @throws IOException
     */
    public SingleThreadReactorServer() throws IOException {
        // 打开Selector
        selector = Selector.open();
        // 打开服务器监听通道
        serverSocketChannel = ServerSocketChannel.open();
        // 设置非阻塞模式
        serverSocketChannel.configureBlocking(false);
        // 绑定监听端口
        serverSocketChannel.bind(new InetSocketAddress(SERVER_PORT));
        // 将服务端通道注册到Selector，监听新连接接受事件 OP_ACCEPT
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
    }

    /**
     * Reactor核心轮询逻辑（单线程死循环）
     */
    public void start() {
        try {
            // 无限轮询就绪事件
            while (true) {
                int readyCount = selector.select();
                if (readyCount == 0) continue;
                // 遍历所有就绪事件的SelectionKey
                Iterator<SelectionKey> keyIterator = selector.selectedKeys().iterator();
                while (keyIterator.hasNext()) {
                    SelectionKey key = keyIterator.next();
                    keyIterator.remove();
                    if (key.isAcceptable()) {
                        handlerAccept(key);
                    } else if (key.isReadable()) {
                        handlerRead(key);
                    }
                }
            }
        } catch (Exception e) {
            log.error("服务器异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理接收新连接
     */
    private void handlerAccept(SelectionKey key) throws  IOException {
        // 强转为服务器监听通道
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        // 接收客户端连接（非阻塞，立即返回）
        SocketChannel clientChannel = serverChannel.accept();
        // 客户端通道设置为非阻塞
        clientChannel.configureBlocking(false);
        // 将通道注册到Selector，监听读事件
        clientChannel.register(selector, SelectionKey.OP_READ);
        log.info("接收新连接：{}", clientChannel.getRemoteAddress());
    }

    /**
     * 处理读事件
     */
    private void handlerRead(SelectionKey key) {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        //分配缓冲区
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        try {
            // 从通道读取数据并写入缓冲区
            int readLen = clientChannel.read(buffer);
            if (readLen > 0) {
                buffer.flip();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);
                String message = new String(data).trim();
                log.info("收到客户端消息：{}", message);
                // 回写数据给客户端
                writeResponse(clientChannel, "服务端已收到：" + message);
            } else if (readLen == -1) {
                log.info("客户端已关闭");
                closeClient(key, clientChannel);
            }
        } catch (Exception e) {
            log.error("处理读事件异常: {}", e.getMessage(), e);
            closeClient(key, clientChannel);
        }
    }

    /**
     * 向客户端回写响应数据
     */
    private void writeResponse(SocketChannel clientChannel, String response) throws IOException {
        ByteBuffer buffer = ByteBuffer.wrap(response.getBytes());
        clientChannel.write(buffer);
    }

    /**
     * 关闭客户端连接
     */
    private void closeClient(SelectionKey key, SocketChannel clientChannel) {
        try {
            log.debug("客户端断开连接");
            //取消事件注册
            key.cancel();
            // 关闭通道
            clientChannel.close();
        } catch (Exception e) {
            log.error("关闭客户端异常: {}", e.getMessage(), e);
        }
    }
}

