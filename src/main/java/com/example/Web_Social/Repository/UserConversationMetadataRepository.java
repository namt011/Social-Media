package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.UserConversationMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserConversationMetadataRepository extends JpaRepository<UserConversationMetadata, Long> {
    Optional<UserConversationMetadata> findByUser_UserIDAndConversationId(Long userId, Long conversationId);
}
