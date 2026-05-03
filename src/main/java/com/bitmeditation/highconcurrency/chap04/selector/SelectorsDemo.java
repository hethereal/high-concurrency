package com.bitmeditation.highconcurrency.chap04.selector;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;

@Slf4j
public class SelectorsDemo {
    public static void main(String[] args) throws IOException {
        startServer();
    }

    public static void startServer() throws IOException {
        // 获取选择器
        Selector selector = Selector.open();
        // 获取通道
        ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
        // 设置非阻塞
        serverSocketChannel.configureBlocking(false);
        // 绑定连接
        serverSocketChannel.bind(new InetSocketAddress(8080));
        log.debug("服务器启动成功");
        // 将通道注册的接收新连接IO事件注册到选择器上
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        // 轮询感兴趣的IO就绪事件（选择键集合）
        while (selector.select() > 0) {
            // 获取键集合
            Iterator<SelectionKey> selectedKeys = selector.selectedKeys().iterator();
            while (selectedKeys.hasNext()) {
                // 获取单个键并处理
                SelectionKey selectionKey = selectedKeys.next();
                // 判断key的就绪事件
                if (selectionKey.isAcceptable()) {
                    log.debug("处理接收新连接");
                    SocketChannel socketChannel = serverSocketChannel.accept();
                    socketChannel.configureBlocking(false);
                    // 将新连接的通道的可读事件注册到选择器上
                    socketChannel.register(selector, SelectionKey.OP_READ);
                } else if (selectionKey.isReadable()) {
                    // 弱选择键的IO事件是可读的，则读数据
                    SocketChannel socketChannel = (SocketChannel) selectionKey.channel();
                    // 读取数据，然后丢弃
                    ByteBuffer buffer = ByteBuffer.allocate(1024);
                    int length = 0;
                    while ((length = socketChannel.read(buffer)) > 0) {
                        buffer.flip();
                        log.debug("读取数据：{}", new String(buffer.array(), 0, length));
                        buffer.clear();
                    }
                    socketChannel.close();
                }
                selectedKeys.remove();
            }
        }
        serverSocketChannel.close();
    }
}
