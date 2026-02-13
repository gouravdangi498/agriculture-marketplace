package com.agri.controller;

import com.agri.dto.MessageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class ChatWebSocketHandler {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload MessageDTO message) {
        // Send message to specific user
        messagingTemplate.convertAndSendToUser(
            String.valueOf(message.getReceiverId()),
            "/queue/messages",
            message
        );
    }

    @MessageMapping("/chat.typing")
    public void typing(@Payload Map<String, Object> typingData) {
        // Send typing indicator to specific user
        String receiverId = String.valueOf(typingData.get("receiverId"));
        messagingTemplate.convertAndSendToUser(
            receiverId,
            "/queue/typing",
            typingData
        );
    }
}