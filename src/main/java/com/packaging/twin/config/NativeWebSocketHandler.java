package com.packaging.twin.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NativeWebSocketHandler 类是一个WebSocket处理器，用于处理WebSocket连接的建立、消息传递、连接关闭等操作。
 * 它支持订阅特定主题的消息，并能够向订阅了特定主题的客户端广播消息。
 */
@Component
@Slf4j
public class NativeWebSocketHandler extends TextWebSocketHandler {

    // 使用ObjectMapper来处理JSON数据的序列化和反序列化
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 存储所有WebSocket会话的映射表，键为会话ID，值为WebSocketSession对象
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    // 存储每个会话订阅的主题集合，键为会话ID，值为订阅的主题集合
    private final Map<String, Set<String>> sessionTopics = new ConcurrentHashMap<>();

    /**
     * 当WebSocket连接建立时调用，将新会话添加到sessions映射中，
     * 并为该会话初始化一个空的主题订阅集合。
     * @param session 新建立的WebSocket会话
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
        sessionTopics.put(session.getId(), new HashSet<>());
        log.info("Native WebSocket connected: {}", session.getId());
    }

    /**
     * 处理接收到的文本消息，根据消息类型进行不同的处理。
     * 支持订阅主题("subscribe")和心跳检测("ping")两种消息类型。
     * @param session 发送消息的WebSocket会话
     * @param message 接收到的文本消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            // 将消息内容解析为Map对象
            Map<String, Object> payload = objectMapper.readValue(
                    message.getPayload(), 
                    new TypeReference<Map<String, Object>>() {}
            );
            
            // 获取消息类型
            String type = (String) payload.get("type");
            
            // 根据消息类型调用相应的处理方法
            if ("subscribe".equals(type)) {
                handleSubscribe(session, payload);
            } else if ("ping".equals(type)) {
                handlePing(session);
            }
            
        } catch (Exception e) {
            log.error("Failed to handle message from {}: {}", session.getId(), e.getMessage());
        }
    }

    /**
     * 处理客户端订阅主题的请求，将请求的主题添加到会话的订阅集合中。
     * @param session 发起订阅请求的WebSocket会话
     * @param payload 包含订阅主题信息的消息内容
     */
    private void handleSubscribe(WebSocketSession session, Map<String, Object> payload) {
        List<String> topics = (List<String>) payload.get("topics");
        if (topics != null) {
            Set<String> subscribedTopics = sessionTopics.get(session.getId());
            subscribedTopics.addAll(topics);
            log.info("Session {} subscribed to topics: {}", session.getId(), topics);
        }
    }

    /**
     * 处理客户端发送的心跳检测(ping)消息，返回pong响应。
     * @param session 发送ping请求的WebSocket会话
     */
    private void handlePing(WebSocketSession session) {
        try {
            Map<String, String> pong = new HashMap<>();
            pong.put("type", "pong");
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(pong)));
        } catch (IOException e) {
            log.error("Failed to send pong to {}: {}", session.getId(), e.getMessage());
        }
    }

    /**
     * 当WebSocket连接关闭时调用，从sessions和sessionTopics中移除该会话。
     * @param session 已关闭的WebSocket会话
     * @param status 连接关闭的状态
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        sessionTopics.remove(session.getId());
        log.info("Native WebSocket disconnected: {}, status: {}", session.getId(), status);
    }

    /**
     * 处理WebSocket传输过程中的错误，记录错误日志。
     * @param session 发生错误的WebSocket会话
     * @param exception 异常信息
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Native WebSocket error for {}: {}", session.getId(), exception.getMessage());
    }

    /**
     * 向所有订阅了指定主题的客户端广播消息。
     * @param topic 消息主题
     * @param data 要广播的数据
     */
    public void broadcast(String topic, Object data) {
        try {
            // 构建包含主题和数据的消息对象
            Map<String, Object> message = new HashMap<>();
            message.put("topic", topic);
            message.put("data", data);
            String json = objectMapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(json);
            
            // 遍历所有会话，向订阅了指定主题的会话发送消息
            for (Map.Entry<String, Set<String>> entry : sessionTopics.entrySet()) {
                if (entry.getValue().contains(topic)) {
                    WebSocketSession session = sessions.get(entry.getKey());
                    if (session != null && session.isOpen()) {
                        session.sendMessage(textMessage);
                    }
                }
            }
        } catch (IOException e) {
            log.error("Failed to broadcast message to topic {}", topic, e);
        }
    }

    /**
     * 向所有连接的客户端广播消息。
     * @param data 要广播的数据
     */
    public void broadcastAll(Object data) {
        try {
            String json = objectMapper.writeValueAsString(data);
            TextMessage message = new TextMessage(json);
            // 遍历所有会话，向所有打开的会话发送消息
            for (WebSocketSession session : sessions.values()) {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            }
        } catch (IOException e) {
            log.error("Failed to broadcast message", e);
        }
    }

    /**
     * 获取当前活跃的WebSocket连接数量。
     * @return 当前活跃的连接数量
     */
    public int getActiveConnections() {
        return sessions.size();
    }
}