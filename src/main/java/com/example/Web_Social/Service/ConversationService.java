package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Message.ConversationDTO;
import com.example.Web_Social.DTO.Message.ParticipantDTO;
import com.example.Web_Social.Entity.*;
import com.example.Web_Social.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ConversationService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private ParticipantRepository participantRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UserConversationMetadataRepository userConversationMetadataRepository;

    @Transactional
    public ConversationDTO createDirectConversation(Long userId1, Long userId2) {
        // Kiểm tra xem cuộc trò chuyện trực tiếp đã tồn tại chưa
        Optional<Conversation> existingConversation = conversationRepository.findDirectConversation(userId1, userId2);
        if (existingConversation.isPresent()) {
            return convertToDTO(existingConversation.get());
        }

        // Lấy thông tin người dùng
        Users user1 = usersRepository.findById(userId1)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Users user2 = usersRepository.findById(userId2)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Tạo cuộc trò chuyện mới
        Conversation conversation = new Conversation();
        conversation.setType(Conversation.ConversationType.DIRECT);
        conversation.setCreator(user1);
        conversation.setCreatedAt(LocalDateTime.now());

        Conversation savedConversation = conversationRepository.save(conversation);

        // Thêm người tham gia
        Participant participant1 = new Participant();
        participant1.setUser(user1);
        participant1.setConversation(savedConversation);
        participant1.setAdmin(true);
        participantRepository.save(participant1);

        Participant participant2 = new Participant();
        participant2.setUser(user2);
        participant2.setConversation(savedConversation);
        participantRepository.save(participant2);

        return convertToDTO(savedConversation);
    }

    @Transactional
    public ConversationDTO createGroupConversation(String name, Long creatorId, List<Long> participantIds) {
        // Kiểm tra tính hợp lệ
        if (participantIds.size() < 2) {
            throw new IllegalArgumentException("Group conversation requires at least 3 members including creator");
        }

        Users creator = usersRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        // Tạo cuộc trò chuyện nhóm
        Conversation conversation = new Conversation();
        conversation.setName(name);
        conversation.setType(Conversation.ConversationType.GROUP);
        conversation.setCreator(creator);
        conversation.setCreatedAt(LocalDateTime.now());

        Conversation savedConversation = conversationRepository.save(conversation);

        // Thêm người tạo làm admin
        Participant creatorParticipant = new Participant();
        creatorParticipant.setUser(creator);
        creatorParticipant.setConversation(savedConversation);
        creatorParticipant.setAdmin(true);
        participantRepository.save(creatorParticipant);

        // Thêm các thành viên khác
        for (Long participantId : participantIds) {
            if (!participantId.equals(creatorId)) {
                Users user = usersRepository.findById(participantId)
                        .orElseThrow(() -> new RuntimeException("User not found: " + participantId));

                Participant participant = new Participant();
                participant.setUser(user);
                participant.setConversation(savedConversation);
                participantRepository.save(participant);
            }
        }

        ConversationDTO dto = convertToDTO(savedConversation);

        // Thông báo cho tất cả người tham gia về cuộc trò chuyện mới
        for (Long participantId : participantIds) {
            messagingTemplate.convertAndSendToUser(
                    participantId.toString(),
                    "/queue/conversations",
                    dto
            );
        }

        return dto;
    }

    public Page<ConversationDTO> getUserConversationsByType(Long userId, String type, Pageable pageable) {
        Page<Conversation> conversations;
        switch (type != null ? type : "") {
            case "pending":
                conversations = conversationRepository.findPendingConversations(userId, pageable);
                break;
            case "important":
                conversations = conversationRepository.findImportantConversations(userId, pageable);
                break;
            case "archived":
                conversations = conversationRepository.findArchivedConversations(userId, pageable);
                break;
            default: // inbox
                conversations = conversationRepository.findInboxConversations(userId, pageable);
                break;
        }
        return conversations.map(this::convertToDTO);
    }

    public List<ParticipantDTO> getParticipants(Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        return conversation.getParticipants().stream()
                .map(this::convertParticipantToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void addParticipant(Long conversationId, Long userId, Long newParticipantId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // Kiểm tra xem người thêm có quyền admin không
        boolean isAdmin = conversation.getParticipants().stream()
                .anyMatch(p -> p.getUser().getUserID().equals(userId) && p.isAdmin());

        if (!isAdmin) {
            throw new RuntimeException("Only admin can add new participants");
        }

        // Kiểm tra xem người được thêm đã tồn tại trong cuộc trò chuyện chưa
        boolean alreadyExists = conversation.getParticipants().stream()
                .anyMatch(p -> p.getUser().getUserID().equals(newParticipantId));

        if (alreadyExists) {
            throw new RuntimeException("User is already in the conversation");
        }

        Users newUser = usersRepository.findById(newParticipantId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Participant newParticipant = new Participant();
        newParticipant.setUser(newUser);
        newParticipant.setConversation(conversation);
        participantRepository.save(newParticipant);

        // Thông báo cho tất cả người tham gia về thành viên mới
        ParticipantDTO participantDTO = convertParticipantToDTO(newParticipant);
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + conversationId + "/participants/add",
                participantDTO
        );

        // Thông báo cho người mới về cuộc trò chuyện
        ConversationDTO conversationDTO = convertToDTO(conversation);
        messagingTemplate.convertAndSendToUser(
                newParticipantId.toString(),
                "/queue/conversations",
                conversationDTO
        );
    }

    @Transactional
    public void removeParticipant(Long conversationId, Long userId, Long participantToRemoveId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // Kiểm tra xem người xóa có quyền admin không hoặc tự xóa chính mình
        boolean isAdmin = conversation.getParticipants().stream()
                .anyMatch(p -> p.getUser().getUserID().equals(userId) && p.isAdmin());

        if (!isAdmin && !userId.equals(participantToRemoveId)) {
            throw new RuntimeException("Only admin can remove participants");
        }

        // Tìm participant để xóa
        Optional<Participant> participantOpt = conversation.getParticipants().stream()
                .filter(p -> p.getUser().getUserID().equals(participantToRemoveId))
                .findFirst();

        if (participantOpt.isPresent()) {
            Participant participant = participantOpt.get();
            participantRepository.delete(participant);

            // Thông báo cho tất cả người tham gia về việc xóa thành viên
            messagingTemplate.convertAndSend(
                    "/topic/conversation/" + conversationId + "/participants/remove",
                    participantToRemoveId
            );

            // Thông báo cho người bị xóa
            messagingTemplate.convertAndSendToUser(
                    participantToRemoveId.toString(),
                    "/queue/conversations/remove",
                    conversationId
            );
        }
    }

    @Transactional
    public void markAsImportant(Long conversationId, Long userId) {
        UserConversationMetadata metadata = userConversationMetadataRepository
                .findByUser_UserIDAndConversationId(userId, conversationId)
                .orElseGet(() -> createNewMetadata(userId, conversationId));
        metadata.setImportant(true);
        userConversationMetadataRepository.save(metadata);
    }

    @Transactional
    public void archiveConversation(Long conversationId, Long userId) {
        UserConversationMetadata metadata = userConversationMetadataRepository
                .findByUser_UserIDAndConversationId(userId, conversationId)
                .orElseGet(() -> createNewMetadata(userId, conversationId));
        metadata.setArchived(true);
        userConversationMetadataRepository.save(metadata);
    }

    private UserConversationMetadata createNewMetadata(Long userId, Long conversationId) {
        UserConversationMetadata metadata = new UserConversationMetadata();
        metadata.setUser(usersRepository.findById(userId).orElseThrow());
        metadata.setConversation(conversationRepository.findById(conversationId).orElseThrow());
        return metadata;
    }

    private ConversationDTO convertToDTO(Conversation conversation) {
        ConversationDTO dto = new ConversationDTO();
        dto.setId(conversation.getId());
        dto.setName(conversation.getName());
        dto.setType(conversation.getType());
        dto.setCreatorId(conversation.getCreator().getUserID());
        dto.setCreatedAt(conversation.getCreatedAt());
        dto.setAvatarUrl(conversation.getAvatarUrl());

        // Lấy danh sách người tham gia
        List<ParticipantDTO> participantDTOs = conversation.getParticipants().stream()
                .map(this::convertParticipantToDTO)
                .collect(Collectors.toList());
        dto.setParticipants(participantDTOs);

        // Lấy tin nhắn mới nhất
        Optional<Message> lastMessageOpt = messageRepository.findTopByConversationIdOrderBySentAtDesc(conversation.getId());
        if (lastMessageOpt.isPresent()) {
            dto.setLastMessage(messageService.convertToDTO(lastMessageOpt.get()));
        }

        return dto;
    }

    private ParticipantDTO convertParticipantToDTO(Participant participant) {
        ParticipantDTO dto = new ParticipantDTO();
        dto.setId(participant.getId());
        dto.setUserId(participant.getUser().getUserID());
        dto.setUserName(participant.getUser().getUserLastName() + " " + participant.getUser().getUserFirstName());
        dto.setUserAvatar(participant.getUser().getUserImageAvatar());
        dto.setAdmin(participant.isAdmin());
        return dto;
    }
}