package com.bitmeditation.highconcurrency.chap04.buffer;

import lombok.extern.slf4j.Slf4j;

import java.nio.IntBuffer;

@Slf4j
public class MarkResetDemo {
    public static void main(String[] args) {
        IntBuffer intBuffer = IntBuffer.allocate(10);
        for (int i = 0; i < 5; i++) {
            intBuffer.put(i + 1);
        }
        intBuffer.flip();
        for (int i = 0; i < 5; i++) {
            if (i == 1) {
                intBuffer.mark();
            }
        }
        intBuffer.reset();
        log.debug("after reset ...");
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
    }
}
