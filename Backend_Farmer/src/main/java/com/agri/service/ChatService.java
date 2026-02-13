package com.agri.service;

import com.agri.dto.*;
import com.agri.entity.*;
import com.agri.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    // ==========================================
    // GET USER CONVERSATIONS
    // ==========================================
    public List<ConversationDTO> getUserConversations(String token) {
        Long userId = extractUserId(token);
        
        System.out.println("🔍 Getting conversations for user: " + userId);
        
        List<Conversation> conversations = conversationRepository
            .findByParticipantIdOrderByLastMessageTimeDesc(userId);
        
        System.out.println("📋 Found " + conversations.size() + " conversations");
        
        return conversations.stream()
            .map(conv -> convertToConversationDTO(conv, userId))
            .collect(Collectors.toList());
    }

    // ==========================================
    // GET MESSAGES
    // ==========================================
    public List<MessageDTO> getMessages(Long conversationId, int page, int size, String token) {
        Long userId = extractUserId(token);
        
        System.out.println("📨 Getting messages for conversation: " + conversationId + ", user: " + userId);
        
        // Verify user is participant
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!isParticipant(conversation, userId)) {
            throw new RuntimeException("Unauthorized access to conversation");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Message> messagesPage = messageRepository.findByConversationId(conversationId, pageable);
        
        List<MessageDTO> messages = messagesPage.getContent().stream()
            .map(msg -> convertToMessageDTO(msg, userId)) // ✅ PASS CURRENT USER ID
            .collect(Collectors.toList());
        
        // Reverse to show oldest first
        Collections.reverse(messages);
        
        System.out.println("✅ Returning " + messages.size() + " messages");
        return messages;
    }

    // ==========================================
    // SEND MESSAGE
    // ==========================================
    public MessageDTO sendMessage(SendMessageRequest request, String token) {
        Long senderId = extractUserId(token);
        
        System.out.println("📤 Sending message from user: " + senderId);
        
        Conversation conversation = conversationRepository.findById(request.getConversationId())
            .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!isParticipant(conversation, senderId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        // Create message
        Message message = Message.builder()
            .conversation(conversation)
            .senderId(senderId)
            .receiverId(request.getReceiverId())
            .content(request.getContent())
            .messageType(request.getMessageType() != null ? request.getMessageType() : "TEXT")
            .isRead(false)
            .createdAt(LocalDateTime.now())
            .build();
        
        message = messageRepository.save(message);
        
        // Update conversation
        conversation.setLastMessage(request.getContent());
        conversation.setLastMessageTime(LocalDateTime.now());
        conversationRepository.save(conversation);
        
        System.out.println("✅ Message sent successfully");
        
        return convertToMessageDTO(message, senderId); // ✅ PASS CURRENT USER ID
    }

    // ==========================================
    // START CONVERSATION
    // ==========================================
    public ConversationDTO startConversation(StartConversationRequest request, String token) {
        Long userId = extractUserId(token);
        
        System.out.println("🔍 Starting conversation:");
        System.out.println("   Current User (Initiator): " + userId);
        System.out.println("   Other User: " + request.getOtherUserId());
        System.out.println("   Crop ID: " + request.getCropId());
        
        // Check if conversation already exists
        Optional<Conversation> existing = conversationRepository
            .findByParticipants(userId, request.getOtherUserId());
        
        if (existing.isPresent()) {
            System.out.println("✅ Conversation already exists: " + existing.get().getId());
            return convertToConversationDTO(existing.get(), userId);
        }
        
        // Verify other user exists
        User otherUser = userRepository.findById(request.getOtherUserId())
            .orElseThrow(() -> new RuntimeException("User not found: " + request.getOtherUserId()));
        
        System.out.println("👤 Other user found: " + otherUser.getName());
        
        // Create new conversation
        Conversation conversation = Conversation.builder()
            .participant1Id(userId)
            .participant2Id(request.getOtherUserId())
            .relatedCropId(request.getCropId())
            .createdAt(LocalDateTime.now())
            .lastMessageTime(LocalDateTime.now())
            .deletedByParticipant1(false)
            .deletedByParticipant2(false)
            .build();
        
        conversation = conversationRepository.save(conversation);
        System.out.println("💾 Conversation created: " + conversation.getId());
        
        // Send initial message if provided
        if (request.getInitialMessage() != null && !request.getInitialMessage().isEmpty()) {
            Message message = Message.builder()
                .conversation(conversation)
                .senderId(userId)
                .receiverId(request.getOtherUserId())
                .content(request.getInitialMessage())
                .messageType("TEXT")
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
            
            messageRepository.save(message);
            
            conversation.setLastMessage(request.getInitialMessage());
            conversationRepository.save(conversation);
            
            System.out.println("📨 Initial message sent");
        }
        
        return convertToConversationDTO(conversation, userId);
    }

    // ==========================================
    // MARK CONVERSATION AS READ
    // ==========================================
    public ApiResponse markConversationAsRead(Long conversationId, String token) {
        Long userId = extractUserId(token);
        
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!isParticipant(conversation, userId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        // Mark all unread messages as read
        messageRepository.markMessagesAsRead(conversationId, userId, LocalDateTime.now());
        
        return new ApiResponse(true, "Messages marked as read");
    }

    // ==========================================
    // DELETE CONVERSATION
    // ==========================================
    public ApiResponse deleteConversation(Long conversationId, String token) {
        Long userId = extractUserId(token);
        
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!isParticipant(conversation, userId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        // Soft delete - just hide from user
        if (userId.equals(conversation.getParticipant1Id())) {
            conversation.setDeletedByParticipant1(true);
        } else {
            conversation.setDeletedByParticipant2(true);
        }
        
        conversationRepository.save(conversation);
        
        return new ApiResponse(true, "Conversation deleted");
    }

    // ==========================================
    // GET UNREAD MESSAGE COUNT
    // ==========================================
    public Integer getUnreadMessageCount(String token) {
        Long userId = extractUserId(token);
        return messageRepository.countUnreadMessagesForUser(userId);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Long extractUserId(String token) {
        String cleanToken = token.replace("Bearer ", "");
        return jwtService.extractUserId(cleanToken);
    }

    private boolean isParticipant(Conversation conversation, Long userId) {
        return conversation.getParticipant1Id().equals(userId) || 
               conversation.getParticipant2Id().equals(userId);
    }

    private ConversationDTO convertToConversationDTO(Conversation conv, Long currentUserId) {
        // ✅ Determine who is the other user
        Long otherUserId = conv.getParticipant1Id().equals(currentUserId) 
            ? conv.getParticipant2Id() 
            : conv.getParticipant1Id();
        
        // ✅ Fetch the other user details
        User otherUser = userRepository.findById(otherUserId)
            .orElseThrow(() -> new RuntimeException("User not found: " + otherUserId));
        
        // ✅ Count unread messages
        Integer unreadCount = messageRepository.countUnreadMessages(conv.getId(), currentUserId);
        
        // ✅ DEBUG LOGS
        System.out.println("🔄 Converting conversation #" + conv.getId());
        System.out.println("   Current User ID: " + currentUserId);
        System.out.println("   Participant 1: " + conv.getParticipant1Id());
        System.out.println("   Participant 2: " + conv.getParticipant2Id());
        System.out.println("   Other User ID: " + otherUserId);
        System.out.println("   Other User Name: " + otherUser.getName());
        
        return ConversationDTO.builder()
            .id(conv.getId())
            .currentUserId(currentUserId) // ✅ This is the logged-in user
            .otherUserId(otherUserId)
            .otherUserName(otherUser.getName())
            .otherUserAvatar(otherUser.getProfileImage())
            .isOnline(false)
            .lastMessage(conv.getLastMessage())
            .lastMessageTime(conv.getLastMessageTime())
            .unreadCount(unreadCount != null ? unreadCount : 0)
            .relatedCropId(conv.getRelatedCropId())
            .build();
    }

    // ✅ UPDATED: Now accepts currentUserId parameter
    private MessageDTO convertToMessageDTO(Message msg, Long currentUserId) {
        User sender = userRepository.findById(msg.getSenderId())
            .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findById(msg.getReceiverId())
            .orElseThrow(() -> new RuntimeException("Receiver not found"));
        
        // ✅ DEBUG
        System.out.println("📨 Converting message:");
        System.out.println("   Sender: " + sender.getName() + " (ID: " + msg.getSenderId() + ")");
        System.out.println("   Receiver: " + receiver.getName() + " (ID: " + msg.getReceiverId() + ")");
        System.out.println("   Current User: " + currentUserId);
        System.out.println("   Is Sent by Current User: " + msg.getSenderId().equals(currentUserId));
        
        return MessageDTO.builder()
            .id(msg.getId())
            .conversationId(msg.getConversation().getId())
            .senderId(msg.getSenderId())
            .senderName(sender.getName())
            .receiverId(msg.getReceiverId())
            .receiverName(receiver.getName())
            .content(msg.getContent())
            .messageType(msg.getMessageType())
            .isRead(msg.getIsRead())
            .createdAt(msg.getCreatedAt())
            .readAt(msg.getReadAt())
            .build();
    }
}