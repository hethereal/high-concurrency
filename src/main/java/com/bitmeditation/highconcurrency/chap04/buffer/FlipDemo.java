package com.bitmeditation.highconcurrency.chap04.buffer;

import lombok.extern.slf4j.Slf4j;

import java.nio.IntBuffer;

@Slf4j
public class FlipDemo {
    public static void main(String[] args) {
        IntBuffer intBuffer = IntBuffer.allocate(20);
        log.info("start write some numbers...");
        for (int i = 0; i < 10; i++) {
            intBuffer.put(i + 1);
        }
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
        log.debug("capacity = {}", intBuffer.capacity());

        intBuffer.flip();
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
        log.debug("capacity = {}", intBuffer.capacity());
    }
}
