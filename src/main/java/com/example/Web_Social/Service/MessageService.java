package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Message.AttachmentDTO;
import com.example.Web_Social.DTO.Message.MessageDTO;
import com.example.Web_Social.DTO.Message.SendMessageRequest;
import com.example.Web_Social.Entity.*;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.ConversationRepository;
import com.example.Web_Social.Repository.MessageAttachmentRepository;
import com.example.Web_Social.Repository.MessageRepository;
import com.example.Web_Social.Repository.UsersRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageAttachmentRepository attachmentRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;


    @Autowired
    private MessageCacheService messageCacheService;

    @Transactional
    public MessageDTO sendMessage(SendMessageRequest request, Long senderId) {
        log.info("Attempting to send message to conversation: {}", request.getConversationId());
        log.info("[DEBUG] senderId ID: {}", senderId);
        // Kiểm tra tính hợp lệ
        Users sender = usersRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Conversation conversation = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // Tạo message mới
        Message message = new Message();
        message.setContent(request.getContent());
        message.setSender(sender);
        message.setConversation(conversation);
        message.setSentAt(LocalDateTime.now());
        message.setRead(false);

        Message savedMessage = messageRepository.save(message);

        // Xử lý file đính kèm nếu có
        if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
            for (AttachmentDTO attachmentDTO : request.getAttachments()) {
                MessageAttachment attachment = new MessageAttachment();
                attachment.setFileUrl(attachmentDTO.getFileUrl());
                attachment.setFileType(attachmentDTO.getFileType());
                attachment.setMessage(savedMessage);
                attachmentRepository.save(attachment);
            }
        }

        // Chuyển đổi sang DTO để gửi về client
        MessageDTO messageDTO = convertToDTO(savedMessage);

        // Cache tin nhắn
        messageCacheService.cacheMessage(messageDTO);

        // Cập nhật số lượng tin nhắn chưa đọc
        messageCacheService.incrementUnreadCount(conversation.getId(), senderId);
        log.info("Broadcasting message to /topic/conversation/{}", conversation.getId());
        // Gửi tin nhắn đến tất cả người tham gia trong cuộc trò chuyện
        messagingTemplate.convertAndSend("/topic/conversation/" + conversation.getId(), messageDTO);
        log.info("Sending personal notifications to participants");
        // Thông báo cho tất cả người tham gia về tin nhắn mới
        for (Participant participant : conversation.getParticipants()) {
            if (!participant.getUser().getUserID().equals(senderId)) {
                messagingTemplate.convertAndSendToUser(
                        participant.getUser().getUserID().toString(),
                        "/queue/messages",
                        messageDTO
                );
            }
        }

        return messageDTO;
    }

    public Page<MessageDTO> getMessages(Long conversationId, Long userId, Pageable pageable) {
        // Kiểm tra tồn tại conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found with id: " + conversationId));

        // Kiểm tra user có trong conversation
        boolean isParticipant = conversation.getParticipants().stream()
                .anyMatch(p -> p.getUser().getUserID().equals(userId));

        if (!isParticipant) {
            throw new AccessDeniedException("User does not have access to this conversation");
        }

        // Thử lấy từ cache trước
        Page<MessageDTO> cachedPage = messageCacheService.getCachedPage(conversationId, pageable);
        if (cachedPage != null && !cachedPage.isEmpty()) {
            return cachedPage;
        }

        // Lấy từ database với kiểm tra deleted flag
        Page<Message> dbPage = messageRepository.findByConversationIdOrderBySentAtDesc(
                conversationId,
                pageable
        );

        // Convert sang DTO
        Page<MessageDTO> dtoPage = dbPage.map(this::convertToDTO);

        // Cache lại
        messageCacheService.cachePage(conversationId, dtoPage);

        return dtoPage;
    }

    @Transactional
    public void markAsRead(Long messageId, Long userId) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();

            // Kiểm tra xem người dùng có trong cuộc trò chuyện không
            boolean isParticipant = message.getConversation().getParticipants().stream()
                    .anyMatch(p -> p.getUser().getUserID().equals(userId));

            if (isParticipant && !message.getSender().getUserID().equals(userId)) {
                message.setRead(true);
                messageRepository.save(message);

                MessageDTO messageDTO = convertToDTO(message);
                messageCacheService.markMessageAsRead(messageDTO, userId);

                // Thông báo cho người gửi tin nhắn rằng tin nhắn đã được đọc
                messagingTemplate.convertAndSendToUser(
                        message.getSender().getUserID().toString(),
                        "/queue/read-receipts",
                        messageId
                );
            }
        }
    }

    @Transactional
    public void deleteMessage(Long messageId, Long userId) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();

            // Chỉ cho phép người gửi xóa tin nhắn
            if (message.getSender().getUserID().equals(userId)) {
                message.setDeleted(true);
                messageRepository.save(message);

                // Thông báo cho tất cả người tham gia về việc xóa tin nhắn
                messagingTemplate.convertAndSend(
                        "/topic/conversation/" + message.getConversation().getId() + "/delete",
                        messageId
                );
            }
        }
    }

    public Long getUnreadMessageCount(Long userId, Long conversationId) {
        return messageCacheService.getUnreadCount(userId, conversationId);
    }

    public boolean isParticipant(Long conversationId, Long userId) {
        return conversationRepository.existsByIdAndParticipants_User_UserID(conversationId, userId);
    }

    MessageDTO convertToDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setContent(message.isDeleted() ? "Tin nhắn đã bị xóa" : message.getContent());
        dto.setSenderId(message.getSender().getUserID());
        dto.setSenderName(message.getSender().getUserFirstName() + " " + message.getSender().getUserLastName());
        dto.setSenderAvatar(message.getSender().getUserImageAvatar());
        dto.setConversationId(message.getConversation().getId());
        dto.setSentAt(message.getSentAt());
        dto.setRead(message.isRead());

        List<AttachmentDTO> attachmentDTOs = new ArrayList<>();
        if (!message.isDeleted() && message.getAttachments() != null) {
            attachmentDTOs = message.getAttachments().stream()
                    .map(attachment -> {
                        AttachmentDTO attachmentDTO = new AttachmentDTO();
                        attachmentDTO.setId(attachment.getId());
                        attachmentDTO.setFileUrl(attachment.getFileUrl());
                        attachmentDTO.setFileType(attachment.getFileType());
                        return attachmentDTO;
                    })
                    .collect(Collectors.toList());
        }
        dto.setAttachments(attachmentDTOs);

        return dto;
    }
}