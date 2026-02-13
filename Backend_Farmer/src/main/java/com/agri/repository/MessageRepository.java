package com.agri.repository;

import com.agri.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // ✅ Fixed: Use conversationId instead of conversation object
  //  Page<Message> findByConversationId(Long conversationId, Pageable pageable);

    // ✅ Fixed: Use receiverId instead of receiver
    Page<Message> findByReceiverIdOrderByCreatedAtDesc(Long receiverId, Pageable pageable);

    // ✅ Count unread messages for a specific conversation
//    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation.id = :conversationId " +
//           "AND m.receiverId = :userId AND m.isRead = false")
//    Integer countUnreadMessages(@Param("conversationId") Long conversationId, 
//                                @Param("userId") Long userId);

    // ✅ Count all unread messages for a user
//    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiverId = :userId AND m.isRead = false")
//    Integer countUnreadMessagesForUser(@Param("userId") Long userId);

    
//    // ✅ Mark messages as read
//    @Modifying
//    @Transactional
//    @Query("UPDATE Message m SET m.isRead = true, m.readAt = :readAt " +
//           "WHERE m.conversation.id = :conversationId AND m.receiverId = :userId AND m.isRead = false")
//    void markMessagesAsRead(@Param("conversationId") Long conversationId, 
//                            @Param("userId") Long userId,
//                            @Param("readAt") LocalDateTime readAt);
//    
    
    
    
    // Get messages for a conversation
    Page<Message> findByConversationId(Long conversationId, Pageable pageable);

    // ✅ Count unread messages in a specific conversation for a user
    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation.id = :conversationId " +
           "AND m.receiverId = :userId AND m.isRead = false")
    Integer countUnreadMessages(@Param("conversationId") Long conversationId, 
                                @Param("userId") Long userId);

    // ✅ Count all unread messages for a user
    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiverId = :userId AND m.isRead = false")
    Integer countUnreadMessagesForUser(@Param("userId") Long userId);

    // ✅ Mark messages as read
    @Query("UPDATE Message m SET m.isRead = true, m.readAt = :readAt " +
           "WHERE m.conversation.id = :conversationId AND m.receiverId = :userId AND m.isRead = false")
    @Modifying
    @Transactional
    void markMessagesAsRead(@Param("conversationId") Long conversationId, 
                           @Param("userId") Long userId, 
                           @Param("readAt") LocalDateTime readAt);
}