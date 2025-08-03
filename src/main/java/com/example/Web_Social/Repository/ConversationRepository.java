package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c JOIN c.participants p WHERE p.user.userID = :userId")
    List<Conversation> findByParticipantsUserId(@Param("userId") Long userId);

    @Query("SELECT c FROM Conversation c JOIN c.participants p1 JOIN c.participants p2 " +
            "WHERE c.type = 'DIRECT' AND p1.user.userID = :userId1 AND p2.user.userID = :userId2")
    Optional<Conversation> findDirectConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    // Inbox: Hộp thư đến (đã trả lời + bạn bè)
    @Query(value = """
    SELECT c.* FROM conversations c
    INNER JOIN participants p ON c.id = p.conversation_id
    LEFT JOIN user_conversation_metadata m
        ON c.id = m.conversation_id AND m.user_id = :userId
    WHERE p.user_id = :userId
    AND (m.is_archived IS NULL OR m.is_archived = false)
    AND (
        c.conversation_type = 'GROUP'
        OR EXISTS (
            SELECT 1 FROM messages msg
            WHERE msg.conversation_id = c.id
            AND msg.sender_id = :userId
        )
        OR EXISTS (
            SELECT 1 FROM friendships f
            WHERE (
                (f.sender_id = :userId AND f.receiver_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
                OR
                (f.receiver_id = :userId AND f.sender_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
            )
            AND f.status = 'ACCEPTED'
        )
    )
    GROUP BY c.id
    ORDER BY
        (SELECT MAX(msg.sent_at) FROM messages msg WHERE msg.conversation_id = c.id) DESC
    """,
            countQuery = """
    SELECT COUNT(DISTINCT c.id) FROM conversations c
    INNER JOIN participants p ON c.id = p.conversation_id
    LEFT JOIN user_conversation_metadata m
        ON c.id = m.conversation_id AND m.user_id = :userId
    WHERE p.user_id = :userId
    AND (m.is_archived IS NULL OR m.is_archived = false)
    AND (c.conversation_type = 'GROUP'
        OR EXISTS (
            SELECT 1 FROM messages msg
            WHERE msg.conversation_id = c.id
            AND msg.sender_id = :userId
        )
        OR EXISTS (
            SELECT 1 FROM friendships f
            WHERE (
                (f.sender_id = :userId AND f.receiver_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
                OR
                (f.receiver_id = :userId AND f.sender_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
            )
            AND f.status = 'ACCEPTED'
        ))
    """,
            nativeQuery = true)
    Page<Conversation> findInboxConversations(
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query(value = """
        SELECT c.* FROM conversations c
        INNER JOIN participants p ON c.id = p.conversation_id
        WHERE c.conversation_type = 'DIRECT'
        AND p.user_id = :userId
        AND NOT EXISTS (
            SELECT 1 FROM messages msg
            WHERE msg.conversation_id = c.id
            AND msg.sender_id = :userId
        )
        AND NOT EXISTS (
            SELECT 1 FROM friendships f
            WHERE (
                (f.sender_id = :userId AND f.receiver_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
                OR
                (f.receiver_id = :userId AND f.sender_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
            )
            AND f.status = 'ACCEPTED'
        )
        AND NOT EXISTS (
            SELECT 1 FROM user_conversation_metadata m
            WHERE m.user_id = :userId
            AND m.conversation_id = c.id
            AND m.is_archived = true
        )
        """,
            countQuery = """
        SELECT COUNT(c.id) FROM conversations c
        INNER JOIN participants p ON c.id = p.conversation_id
        WHERE c.conversation_type = 'DIRECT'
        AND p.user_id = :userId
        AND NOT EXISTS (
            SELECT 1 FROM messages msg
            WHERE msg.conversation_id = c.id
            AND msg.sender_id = :userId)
        AND NOT EXISTS (SELECT 1 FROM friendships f
            WHERE (
                (f.sender_id = :userId AND f.receiver_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
                OR
                (f.receiver_id = :userId AND f.sender_id = (
                    SELECT p2.user_id FROM participants p2
                    WHERE p2.conversation_id = c.id
                    AND p2.user_id != :userId
                    LIMIT 1
                ))
            )
            AND f.status = 'ACCEPTED')
        AND NOT EXISTS (
            SELECT 1 FROM user_conversation_metadata m
            WHERE m.user_id = :userId
            AND m.conversation_id = c.id
            AND m.is_archived = true
        )
        """,
            nativeQuery = true)
    Page<Conversation> findPendingConversations(
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query(value = """
        SELECT c.* FROM conversations c
        INNER JOIN user_conversation_metadata m
            ON c.id = m.conversation_id
            AND m.user_id = :userId
            AND m.is_important = true
        INNER JOIN participants p ON c.id = p.conversation_id
            AND p.user_id = :userId
        ORDER BY m.last_updated DESC
        """,
            countQuery = "SELECT COUNT(*) FROM user_conversation_metadata WHERE user_id = :userId AND is_important = true",
            nativeQuery = true)
    Page<Conversation> findImportantConversations(
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query(value = """
        SELECT c.* FROM conversations c
        INNER JOIN user_conversation_metadata m
            ON c.id = m.conversation_id
            AND m.user_id = :userId
            AND m.is_archived = true
        INNER JOIN participants p ON c.id = p.conversation_id
            AND p.user_id = :userId
        ORDER BY m.last_updated DESC
        """,
            countQuery = "SELECT COUNT(*) FROM user_conversation_metadata WHERE user_id = :userId AND is_archived = true",
            nativeQuery = true)
    Page<Conversation> findArchivedConversations(
            @Param("userId") Long userId,
            Pageable pageable
    );

    boolean existsByIdAndParticipants_User_UserID(Long conversationId, Long userId);
}