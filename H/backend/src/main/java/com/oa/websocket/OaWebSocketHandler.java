package com.oa.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息中心 WebSocket 处理器（骨架）
 *
 * 统一支撑公告提醒、审批通知与任务消息推送。
 * 待完善（对应开题报告关键问题1）：
 * 1. 心跳检测：客户端定时发送 {"type":"ping"}，服务端回复 {"type":"pong"}，超时未收到则关闭连接；
 * 2. 断线重连：前端 onclose 后指数退避重连；
 * 3. 消息补发：连接断开期间的消息落库 message 表，重连后由前端主动拉取未读消息。
 */
@Slf4j
@Component
public class OaWebSocketHandler extends TextWebSocketHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** userId -> session 在线连接池 */
    private static final Map<Long, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = getUserId(session);
        if (userId != null) {
            SESSIONS.put(userId, session);
            log.info("WebSocket 连接建立：userId={}", userId);
            // 连接建立后推送一条欢迎消息
            sendMessage(userId, "{\"type\":\"connected\"}");
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        // 心跳处理
        if (payload.contains("\"ping\"")) {
            session.sendMessage(new TextMessage("{\"type\":\"pong\"}"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = getUserId(session);
        if (userId != null) {
            SESSIONS.remove(userId);
            log.info("WebSocket 连接关闭：userId={}，status={}", userId, status);
        }
    }

    /**
     * 向指定用户推送消息（业务代码调用此方法实现实时推送）
     */
    public void sendMessage(Long userId, String messageJson) {
        WebSocketSession session = SESSIONS.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(messageJson));
            } catch (IOException e) {
                log.error("消息推送失败：userId={}", userId, e);
            }
        }
    }

    private Long getUserId(WebSocketSession session) {
        String path = session.getUri() != null ? session.getUri().getPath() : "";
        // /ws/{userId}
        String[] parts = path.split("/");
        if (parts.length >= 3) {
            try {
                return Long.valueOf(parts[parts.length - 1]);
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }
}
