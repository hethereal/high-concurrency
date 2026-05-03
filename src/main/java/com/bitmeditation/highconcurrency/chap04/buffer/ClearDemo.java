package com.bitmeditation.highconcurrency.chap04.buffer;

import lombok.extern.slf4j.Slf4j;

import java.nio.IntBuffer;

@Slf4j
public class ClearDemo {
    public static void main(String[] args) {
        IntBuffer intBuffer = IntBuffer.allocate(10);
        for (int i = 0; i < 10; i++) {
            intBuffer.put(i + 1);
        }
        intBuffer.flip();
        while (intBuffer.hasRemaining()) {
            log.info("{}", intBuffer.get());
        }
        intBuffer.clear();
        log.debug("after clear ...");
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
        log.debug("capacity = {}", intBuffer.capacity());
    }
}
