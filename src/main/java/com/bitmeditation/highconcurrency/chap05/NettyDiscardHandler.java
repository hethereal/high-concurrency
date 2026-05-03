package com.bitmeditation.highconcurrency.chap05;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NettyDiscardHandler extends ChannelInboundHandlerAdapter {
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf in = (ByteBuf) msg;
        try {
            log.debug("收到数据：");
            while (in.isReadable()) {
                log.debug("{}", in.readByte());
            }
        } finally {
            ReferenceCountUtil.release(msg);
        }
    }
}
