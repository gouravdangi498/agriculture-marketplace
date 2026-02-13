package com.agri.controller;

import com.agri.dto.*;
import com.agri.entity.Conversation;
import com.agri.repository.ConversationRepository;
import com.agri.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatService chatService;
    
    @Autowired
    private ConversationRepository conversationRepository;
    
    
 // ✅ DEBUG ENDPOINT - Remove after fixing
    @GetMapping("/debug/conversations/{userId}")
    public ResponseEntity<?> debugConversations(@PathVariable Long userId) {
        List<Conversation> allConvs = conversationRepository.findAll();
        List<Conversation> userConvs = conversationRepository.findByParticipantIdOrderByLastMessageTimeDesc(userId);
        
        Map<String, Object> debug = new HashMap<>();
        debug.put("totalConversations", allConvs.size());
        debug.put("userConversations", userConvs.size());
        debug.put("allConversations", allConvs);
        debug.put("userConversationsList", userConvs);
        
        return ResponseEntity.ok(debug);
    }
    // Get all conversations for current user
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationDTO>> getConversations(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.getUserConversations(token));
    }

    // Get messages for a conversation
    @GetMapping("/messages/{conversationId}")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.getMessages(conversationId, page, size, token));
    }

    // Send a message
    @PostMapping("/messages")
    public ResponseEntity<MessageDTO> sendMessage(
            @RequestBody SendMessageRequest request,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.sendMessage(request, token));
    }

    // Start new conversation
    @PostMapping("/conversations")
    public ResponseEntity<ConversationDTO> startConversation(
            @RequestBody StartConversationRequest request,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.startConversation(request, token));
    }

    // Mark conversation as read
    @PutMapping("/conversations/{conversationId}/read")
    public ResponseEntity<ApiResponse> markAsRead(
            @PathVariable Long conversationId,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.markConversationAsRead(conversationId, token));
    }

    // Delete conversation
    @DeleteMapping("/conversations/{conversationId}")
    public ResponseEntity<ApiResponse> deleteConversation(
            @PathVariable Long conversationId,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.deleteConversation(conversationId, token));
    }

    // Get unread message count
    @GetMapping("/unread-count")
    public ResponseEntity<Integer> getUnreadCount(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(chatService.getUnreadMessageCount(token));
    }
}