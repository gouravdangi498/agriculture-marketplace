package com.agri.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationDTO {
    private Long id;
    private Long currentUserId;
    private Long otherUserId;
    private String otherUserName;
    private String otherUserAvatar;
    private Boolean isOnline;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer unreadCount;
    private Long relatedCropId;
    private String relatedCropName;
    
    
}