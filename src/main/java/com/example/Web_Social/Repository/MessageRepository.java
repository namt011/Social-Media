package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByConversationIdOrderBySentAtDesc(
            Long conversationId,
            Pageable pageable
    );

    Page<Message> findByConversationIdAndDeletedFalseOrderBySentAtDesc(
            Long conversationId,
            Pageable pageable
    );
    Optional<Message> findTopByConversationIdOrderBySentAtDesc(Long conversationId);

    int countByConversationIdAndIsReadFalseAndSenderUserIDNot(Long conversationId, Long senderUserId);
}