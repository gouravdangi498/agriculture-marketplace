package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    private Long conversationId;
    private Long receiverId;
    private String content;
    private String messageType;  // TEXT, IMAGE, FILE (default: TEXT)
}