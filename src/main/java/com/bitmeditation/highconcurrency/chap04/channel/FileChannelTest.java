package com.bitmeditation.highconcurrency.chap04.channel;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

@Slf4j
public class FileChannelTest {
    public static void main(String[] args) throws IOException {
        File srcFile = ResourceUtils.getFile("classpath:test.txt");
        File destFile = ResourceUtils.getFile("classpath:test_copy.txt");
        if (!destFile.exists()) {
            boolean isCreated = destFile.createNewFile();
            log.info("{} is created: {}", destFile.getName(), isCreated);
        }
        long start = System.currentTimeMillis();
        try (FileInputStream fis = new FileInputStream(srcFile);
             FileOutputStream fos = new FileOutputStream(destFile);
             FileChannel srcChannel = fis.getChannel();
             FileChannel destChannel = fos.getChannel()) {
            int length = -1;
            // 新建ByteBuffer 处于写模式
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            // 从输入通道读取到Buffer
            while ((length = srcChannel.read(buffer)) != -1) {
                // 第一次模式切换：从写模式到读模式
                buffer.flip();
                int outLength = 0;
                // 将Buffer的数据写入输出通道
                while ((outLength = destChannel.write(buffer)) != 0) {
                    log.debug("写入的字节数：{}", outLength);
                }
                // 第二次模式切换：从读模式到写模式
                buffer.clear();
            }
            // 强制刷新的磁盘
            destChannel.force(true);
            log.info("耗时：{}", System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("", e);
        }
    }
}
