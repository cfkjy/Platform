package com.jingshe.studyroom.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 门店座位实时推送
 */
@Slf4j
@Component
@ServerEndpoint("/ws/{storeId}")
public class SeatWebSocketServer {

    private static final Map<Long, Set<Session>> STORE_SESSIONS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("storeId") Long storeId) {
        STORE_SESSIONS.computeIfAbsent(storeId, key -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("WebSocket 连接建立，门店：{}，连接数：{}", storeId, STORE_SESSIONS.get(storeId).size());
    }

    @OnClose
    public void onClose(Session session, @PathParam("storeId") Long storeId) {
        Set<Session> sessions = STORE_SESSIONS.get(storeId);
        if (sessions != null) {
            sessions.remove(session);
        }
    }

    @OnError
    public void onError(Session session, Throwable error, @PathParam("storeId") Long storeId) {
        log.warn("WebSocket 异常，门店：{}，原因：{}", storeId, error.getMessage());
        onClose(session, storeId);
    }

    @OnMessage
    public void onMessage(String message, @PathParam("storeId") Long storeId) {
        log.debug("收到门店 {} 的消息：{}", storeId, message);
    }

    /**
     * 向指定门店的所有客户端广播座位变更
     */
    public static void sendToStore(Long storeId, String message) {
        Set<Session> sessions = STORE_SESSIONS.get(storeId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        for (Session session : sessions) {
            if (!session.isOpen()) {
                continue;
            }
            try {
                // 同一 Session 的写入必须串行，否则并发广播会抛 TEXT_FULL_WRITING
                synchronized (session) {
                    if (session.isOpen()) {
                        session.getBasicRemote().sendText(message);
                    }
                }
            } catch (IOException | IllegalStateException e) {
                log.warn("WebSocket 推送失败：{}", e.getMessage());
            }
        }
    }
}
