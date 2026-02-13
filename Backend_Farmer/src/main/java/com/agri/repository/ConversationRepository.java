package com.agri.repository;

import com.agri.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    // ✅ FIXED: Get all conversations for a user (not deleted by them)
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.participant1Id = :userId AND (c.deletedByParticipant1 = false OR c.deletedByParticipant1 IS NULL)) OR " +
           "(c.participant2Id = :userId AND (c.deletedByParticipant2 = false OR c.deletedByParticipant2 IS NULL)) " +
           "ORDER BY c.lastMessageTime DESC")
    List<Conversation> findByParticipantIdOrderByLastMessageTimeDesc(@Param("userId") Long userId);

    // ✅ FIXED: Find conversation between two users
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.participant1Id = :user1 AND c.participant2Id = :user2) OR " +
           "(c.participant1Id = :user2 AND c.participant2Id = :user1)")
    Optional<Conversation> findByParticipants(@Param("user1") Long user1, @Param("user2") Long user2);
}