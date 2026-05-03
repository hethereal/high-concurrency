package com.bitmeditation.highconcurrency.chap04.channel;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

@Slf4j
public class ServerSocketChannelDemo {
    public static void main(String[] args) throws IOException {
        // 获取一个服务器套接字通道
        ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
        // 获取新连接的套接字通道
        SocketChannel socketChannel = serverSocketChannel.accept();
        // 设置为非阻塞模式
        socketChannel.configureBlocking(false);
    }
}
