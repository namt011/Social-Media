package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    Optional<Participant> findByUserUserIDAndConversationId(Long userId, Long conversationId);
}