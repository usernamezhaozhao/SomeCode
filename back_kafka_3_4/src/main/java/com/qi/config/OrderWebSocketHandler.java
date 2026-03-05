package com.qi.config;

import com.qi.entity.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

public class OrderWebSocketHandler extends TextWebSocketHandler {

    // 存储所有在线会话
    private static final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("WebSocket 连接建立，当前连接数：" + sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        System.out.println("WebSocket 连接关闭，当前连接数：" + sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("WebSocket 传输错误：" + exception.getMessage());
        sessions.remove(session);
    }

    /**
     * 广播订单状态给所有连接的客户端
     */
    public void broadcastOrderStatus(OrderStatus orderStatus) {
        ObjectNode message = objectMapper.createObjectNode();
        message.put("type", "orderStatus");
        message.put("orderId", orderStatus.getOrderId());
        message.put("productName", orderStatus.getProductName());
        message.put("status", orderStatus.getStatus());
        message.put("message", orderStatus.getMessage());
        message.put("updateTime", orderStatus.getUpdateTime().toString());

        TextMessage textMessage = new TextMessage(message.toString());

        for (WebSocketSession session : sessions) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            } catch (IOException e) {
                e.printStackTrace();
                sessions.remove(session);
            }
        }
    }
}