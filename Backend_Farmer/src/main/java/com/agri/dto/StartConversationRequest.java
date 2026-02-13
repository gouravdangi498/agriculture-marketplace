package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartConversationRequest {
    private Long otherUserId;
    private Long cropId;         // Optional - if conversation is about a specific crop
    private String initialMessage;  // Optional - first message to send
}