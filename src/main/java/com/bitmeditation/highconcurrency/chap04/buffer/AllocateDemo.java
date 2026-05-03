package com.bitmeditation.highconcurrency.chap04.buffer;

import lombok.extern.slf4j.Slf4j;

import java.nio.IntBuffer;

@Slf4j
public class AllocateDemo {
    public static void main(String[] args) {
        IntBuffer intBuffer = IntBuffer.allocate(20);
        log.info("intBuffer.array() = {}", intBuffer.array());
        log.info("intBuffer.limit() = {}", intBuffer.limit());
        log.info("intBuffer.capacity() = {}", intBuffer.capacity());
        log.info("intBuffer.position() = {}", intBuffer.position());
    }
}
