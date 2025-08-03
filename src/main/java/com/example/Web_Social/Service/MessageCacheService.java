package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Message.MessageDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MessageCacheService {

    // Key templates
    private static final String CONVERSATION_PAGE_KEY = "conversation:%d:page:%d:size:%d";
    private static final String LAST_MESSAGE_KEY = "conversation:%d:last_message";
    private static final String UNREAD_COUNT_KEY = "user:%d:conversation:%d:unread";
    private static final String PARTICIPANTS_KEY = "conversation:%d:participants";

    private static final String INDIVIDUAL_MESSAGE_KEY = "conversation:%d:message:%d";



    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper redisObjectMapper; // Đổi tên biến

    @Autowired
    public MessageCacheService(
            RedisTemplate<String, Object> redisTemplate,
            @Qualifier("redisObjectMapper") ObjectMapper redisObjectMapper
    ) {
        this.redisTemplate = redisTemplate;
        this.redisObjectMapper = redisObjectMapper;
    }

    // Phương thức cache theo trang
    public void cachePage(Long conversationId, Page<MessageDTO> page) {
        String key = String.format(
                CONVERSATION_PAGE_KEY,
                conversationId,
                page.getNumber(),
                page.getSize()
        );

        try {
            // Sử dụng RedisTemplate đã được cấu hình
            redisTemplate.opsForValue().set(
                    key,
                    page,
                    1,
                    TimeUnit.HOURS
            );
        } catch (Exception e) {
            log.error("Error caching page", e);
        }
    }

    public Page<MessageDTO> getCachedPage(Long conversationId, Pageable pageable) {
        String key = String.format(
                CONVERSATION_PAGE_KEY,
                conversationId,
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        try {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached instanceof Page) {
                return (Page<MessageDTO>) cached;
            }
            return null;
        } catch (Exception e) {
            log.error("Deserialization error, deleting corrupted cache: {}", key);
            redisTemplate.delete(key);
            return null;
        }
    }

    // Cache tin nhắn cuối cùng (giữ nguyên)
    public void cacheLastMessage(MessageDTO message) {
        String key = String.format(LAST_MESSAGE_KEY, message.getConversationId());
        redisTemplate.opsForValue().set(
                key,
                message,
                2, // Thời gian sống 2 giờ
                TimeUnit.HOURS
        );
    }

    // Lấy tin nhắn cuối cùng (giữ nguyên)
    public MessageDTO getLastMessage(Long conversationId) {
        String key = String.format(LAST_MESSAGE_KEY, conversationId);
        Object message = redisTemplate.opsForValue().get(key);
        return convertToMessageDTO(message);
    }

    // Cập nhật unread count (giữ nguyên)
    public void updateUnreadCount(Long conversationId, Long userId, int delta) {
        String key = String.format(UNREAD_COUNT_KEY, userId, conversationId);
        if (delta > 0) {
            redisTemplate.opsForValue().increment(key, delta);
        } else {
            redisTemplate.opsForValue().decrement(key, -delta);
        }
        redisTemplate.expire(key, 30, TimeUnit.DAYS);
    }

    // Lấy unread count (giữ nguyên)
    public Long getUnreadCount(Long userId, Long conversationId) {
        String key = String.format(UNREAD_COUNT_KEY, userId, conversationId);
        Object count = redisTemplate.opsForValue().get(key);
        return count != null ? ((Number) count).longValue() : 0L;
    }

    // Cache participants (mới)
    public void cacheParticipants(Long conversationId, List<Long> participantIds) {
        String key = String.format(PARTICIPANTS_KEY, conversationId);
        redisTemplate.opsForList().rightPushAll(key, participantIds.toArray());
        redisTemplate.expire(key, 7, TimeUnit.DAYS);
    }

    // Lấy participants từ cache (mới)
    public List<Long> getCachedParticipants(Long conversationId) {
        String key = String.format(PARTICIPANTS_KEY, conversationId);
        List<Object> participants = redisTemplate.opsForList().range(key, 0, -1);
        return participants.stream()
                .map(obj -> ((Number) obj).longValue())
                .collect(Collectors.toList());
    }

    // Cache từng tin nhắn riêng lẻ
    public void cacheMessage(MessageDTO message) {
        // Cache tin nhắn cá nhân
        String messageKey = String.format(
                INDIVIDUAL_MESSAGE_KEY,
                message.getConversationId(),
                message.getId()
        );
        redisTemplate.opsForValue().set(
                messageKey,
                message,
                2,
                TimeUnit.HOURS
        );

        // Cập nhật tin nhắn cuối cùng
        cacheLastMessage(message);
    }

    // Tăng unread count cho tất cả thành viên (trừ người gửi)
    public void incrementUnreadCount(Long conversationId, Long senderId) {
        List<Long> participantIds = getCachedParticipants(conversationId);

        participantIds.stream()
                .filter(pid -> !pid.equals(senderId))
                .forEach(pid -> updateUnreadCount(
                        conversationId,
                        pid,
                        1 // Tăng 1 cho mỗi người
                ));
    }

    // Đánh dấu tin nhắn đã đọc và giảm unread count
    public void markMessageAsRead(MessageDTO message, Long userId) {
        // Giảm count
        updateUnreadCount(
                message.getConversationId(),
                userId,
                -1 // Giảm 1
        );

        // Đánh dấu trong cache message
        String messageKey = String.format(
                INDIVIDUAL_MESSAGE_KEY,
                message.getConversationId(),
                message.getId()
        );
        MessageDTO cachedMessage = convertToMessageDTO(redisTemplate.opsForValue().get(messageKey));
        if (cachedMessage != null) {
            cachedMessage.getReadBy().add(userId);
            redisTemplate.opsForValue().set(
                    messageKey,
                    cachedMessage,
                    2,
                    TimeUnit.HOURS
            );
        }
    }

    private Page<MessageDTO> convertMapToPage(Map<?, ?> map) {
        try {
            List<MessageDTO> content = redisObjectMapper.convertValue(
                    map.get("content"),
                    new TypeReference<List<MessageDTO>>() {}
            );

            return new PageImpl<>(
                    content,
                    Pageable.ofSize((int) map.get("size")).withPage((int) map.get("number")),
                    ((Number) map.get("totalElements")).longValue()
            );
        } catch (Exception e) {
            return new PageImpl<>(Collections.emptyList());
        }
    }

    private MessageDTO convertToMessageDTO(Object obj) {
        MessageDTO dto = redisObjectMapper.convertValue(obj, MessageDTO.class); // Đổi ở đây
        if (dto != null && dto.getReadBy() == null) {
            dto.setReadBy(new ArrayList<>());
        }
        return dto;
    }
}