package com.bitmeditation.highconcurrency.chap04.channel;

import lombok.extern.slf4j.Slf4j;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

@Slf4j
public class FileChannelDemo {
    public static void main(String[] args) throws FileNotFoundException {
        // 获取文件输入流
        try (FileInputStream fis = new FileInputStream("test.txt")) {
            // 获取文件流的通道
            FileChannel inChannel = fis.getChannel();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 获取文件输出流
        try (FileOutputStream fos = new FileOutputStream("test.txt")) {
            // 获取文件输出流的通道
            FileChannel outChannel = fos.getChannel();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 通过文件随机访问来获取文件通道
        try (RandomAccessFile rFile = new RandomAccessFile("test.txt", "rw")) {
            // 获取通道：可读可写
            FileChannel channel = rFile.getChannel();
            // 获取一个字节缓冲区
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int length = -1;
            // 调用通道的read方法，读取数据并写入字节类型的缓冲区
            while ((length = channel.read(buffer)) != -1) {
                log.debug("读到字节数：{}", length);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 从缓冲区中写入数据到通道
        try (RandomAccessFile rFile = new RandomAccessFile("test.txt", "rw")) {
            FileChannel channel = rFile.getChannel();
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            // 需要将缓冲区切换成读模式
            buffer.flip();
            int outLength = 0;
            while ((outLength = channel.write(buffer)) != 0) {
                log.debug("写入字节数：{}", outLength);
            }
            channel.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
