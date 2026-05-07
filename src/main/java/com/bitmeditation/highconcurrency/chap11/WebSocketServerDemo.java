package com.bitmeditation.highconcurrency.chap11;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ServerEndpoint("/websocket/{userId}")
public class WebSocketServerDemo {
    // 线程安全的Map：存储客户端连接会话（key=userId, value=Session）
    private static final ConcurrentHashMap<String, Session> SESSION_POOL = new ConcurrentHashMap<>();

    private Session session;
    private String userId;

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        this.session = session;
        this.userId = userId;
        SESSION_POOL.put(userId, session);
        log.info("[WebSocket]新客户端连接成功，用户ID：{}, 当前在线人数：{}", userId, SESSION_POOL.size());
        sendMessage("连接成功！当前在线人数：" + SESSION_POOL.size());
    }

    @OnClose
    public void onClose() {
        SESSION_POOL.remove(userId);
        log.info("[WebSocket]用户ID：{}断开连接，当前在线人数：{}", userId, SESSION_POOL.size());
    }

    @OnMessage
    public void onMessage(String message) {
        log.info("[WebSocket]收到用户ID：{}的消息：{}", userId, message);
        sendMessage("收到消息：" + message);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("[WebSocket]用户ID：{}异常断开连接，当前在线人数：{}", userId, SESSION_POOL.size(), throwable);
    }


    public void sendMessage(String message) {
        try {
            this.session.getBasicRemote().sendText(message);
        } catch (Exception e) {
            log.error("[WebSocket]发送消息异常：{}, 用户ID={}", e.getMessage(), userId, e);
        }
    }

}
