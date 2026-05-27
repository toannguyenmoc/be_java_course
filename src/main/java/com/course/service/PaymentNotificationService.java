package com.course.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class PaymentNotificationService extends TextWebSocketHandler {
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Autowired
    private RedisService redisService;

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();

        // Parse JSON
        JsonNode json = new ObjectMapper().readTree(payload);

        String type = json.get("type").asText();
        String orderId = json.has("orderId") ? json.get("orderId").asText() : null;

        switch (type) {
            case "REGISTER":
                // FE đăng ký listen order
                sessions.put(orderId, session);
                break;

            case "CANCEL":
                redisService.deleteToken(orderId);

                break;

            default:
                System.out.println("Unknown message type: " + type);
        }
    }

    // Khi đơn hàng thanh toán
    public void notifyPaid(String order, String slug) throws Exception {
        WebSocketSession session = sessions.get(order.trim());
        if (session != null && session.isOpen()) {
            String json = String.format(
                    "{\"order\":\"%s\",\"status\":\"PAID\",\"slug\":\"%s\"}",
                    order, slug);
            session.sendMessage(new TextMessage(json));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.values().removeIf(s -> s.getId().equals(session.getId()));
    }

}
