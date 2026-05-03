package com.bitmeditation.highconcurrency.chap04.buffer;

import lombok.extern.slf4j.Slf4j;

import java.nio.IntBuffer;

@Slf4j
public class GetDemo {
    public static void main(String[] args) {
        IntBuffer intBuffer = IntBuffer.allocate(20);
        for (int i = 0; i < 10; i++) {
            intBuffer.put(i + 1);
        }
        intBuffer.flip();
        for (int i = 0; i < 5; i++) {
            int j = intBuffer.get();
            log.debug("{}", j);
        }
        log.debug("after get 5 int ...");
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
        log.debug("capacity = {}", intBuffer.capacity());
        for (int i = 0; i < 5; i++) {
            int j = intBuffer.get();
            log.debug("{}", j);
        }
        log.debug("after get 5 int ...");
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
        log.debug("capacity = {}", intBuffer.capacity());

        intBuffer.rewind();
        log.debug("after rewind ... ");
        log.debug("position = {}", intBuffer.position());
        log.debug("limit = {}", intBuffer.limit());
        log.debug("capacity = {}", intBuffer.capacity());

    }
}
