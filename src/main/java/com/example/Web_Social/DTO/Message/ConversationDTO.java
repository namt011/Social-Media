package com.example.Web_Social.DTO.Message;

import com.example.Web_Social.Entity.Conversation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDTO {
    private Long id;
    private String name;
    private Conversation.ConversationType type;
    private Long creatorId;
    private List<ParticipantDTO> participants;
    private MessageDTO lastMessage;
    private LocalDateTime createdAt;
    private String avatarUrl;
}