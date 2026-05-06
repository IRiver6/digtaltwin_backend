package com.packaging.twin.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket配置类
 * 配置WebSocket消息代理和WebSocket端点
 */
@Configuration // 标识为配置类
@EnableWebSocket // 启用WebSocket支持
@EnableWebSocketMessageBroker // 启用WebSocket消息代理
@RequiredArgsConstructor // 使用lombok的@RequiredArgsConstructor注解，自动生成final字段的构造函数
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer, WebSocketConfigurer {

    private final NativeWebSocketHandler nativeWebSocketHandler; // 注入原生WebSocket处理器

    /**
     * 注册STOMP端点
     * @param registry STOMP端点注册器
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册STOMP端点，支持SockJS
        registry.addEndpoint("/ws/production")
                .setAllowedOriginPatterns("*") // 允许所有来源的连接
                .withSockJS(); // 启用SockJS支持

        // 注册原生WebSocket端点
        registry.addEndpoint("/ws/native")
                .setAllowedOriginPatterns("*"); // 允许所有来源的连接
    }

    /**
     * 配置消息代理
     * @param registry 消息代理注册器
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 启用简单的基于内存的消息代理，订阅以"/topic"为前缀的目的地
        registry.enableSimpleBroker("/topic");
        // 设置应用程序的目的地前缀，以"/app"为前缀的消息将路由到带有@MessageMapping注解的方法
        registry.setApplicationDestinationPrefixes("/app");
    }

    /**
     * 注册WebSocket处理器
     * @param registry WebSocket处理器注册器
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册原生WebSocket处理器，处理"/ws"路径的连接
        registry.addHandler(nativeWebSocketHandler, "/ws")
                .setAllowedOriginPatterns("*"); // 允许所有来源的连接
        // 注册原生WebSocket处理器，处理"/ws/production"路径的连接
        registry.addHandler(nativeWebSocketHandler, "/ws/production")
                .setAllowedOriginPatterns("*"); // 允许所有来源的连接
    }
}