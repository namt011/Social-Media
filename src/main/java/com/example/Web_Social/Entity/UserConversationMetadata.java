package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_conversation_metadata")
@Getter
@Setter
public class UserConversationMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @ManyToOne
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Column(name = "is_archived")
    private boolean archived = false;

    @Column(name = "is_important")
    private boolean important = false;

    @Column(name = "has_replied")
    private boolean hasReplied = false;

    @Column(name = "last_read_message_id")
    private Long lastReadMessageId;
}
