package com.agri.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageDTO {
    private Long id;
    private Long conversationId;
    private Long senderId;
    private String senderName;
    private Long receiverId;
    private String receiverName;
    private String content;
    private String messageType;  // TEXT, IMAGE, FILE
    private Boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    
}