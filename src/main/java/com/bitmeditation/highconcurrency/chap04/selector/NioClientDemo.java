package com.bitmeditation.highconcurrency.chap04.selector;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

@Slf4j
public class NioClientDemo {
    public static void main(String[] args) throws IOException {
        startClient();
    }

    public static void startClient() throws IOException {
        InetSocketAddress address = new InetSocketAddress("127.0.0.1", 8080);
        // 获取通道
        SocketChannel socketChannel = SocketChannel.open(address);
        // 配置为非阻塞
        socketChannel.configureBlocking(false);
        // 不断自旋，等待连接完成
        while (!socketChannel.finishConnect()) {
        }
        log.info("连接成功！");
        // 分配指定的缓冲区大小
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        buffer.put("hello".getBytes());
        buffer.flip();
        // 发送到服务器
        socketChannel.write(buffer);
        log.info("发送成功！");
        socketChannel.shutdownOutput();
        socketChannel.close();
    }
}
