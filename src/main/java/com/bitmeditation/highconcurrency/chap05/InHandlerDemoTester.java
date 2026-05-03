package com.bitmeditation.highconcurrency.chap05;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InHandlerDemoTester {
    public static void main(String[] args) {
        final InHandlerDemo inHandlerDemo = new InHandlerDemo();
        ChannelInitializer<EmbeddedChannel> i = new ChannelInitializer<EmbeddedChannel>() {
            @Override
            protected void initChannel(EmbeddedChannel ch) throws Exception {
                ch.pipeline().addLast(inHandlerDemo);
            }
        };
        // 创建一个EmbeddedChannel
        EmbeddedChannel channel = new EmbeddedChannel(i);
        ByteBuf buf = Unpooled.buffer();
        buf.writeInt(1);
        // 模拟入站，向嵌入式通道写入一个入站数据包
        channel.writeInbound(buf);
        channel.flush();
        // 模拟入站，再写入一个数据包
        channel.writeInbound(buf);
        channel.flush();
        // 通道关闭
        channel.close();
    }
}
