package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.ApiResponse;
import com.example.Web_Social.DTO.Message.MessageDTO;
import com.example.Web_Social.DTO.Message.SendMessageRequest;
import com.example.Web_Social.Exceptions.AccessDeniedException;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Service.ConversationService;
import com.example.Web_Social.Service.MessageService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Collections;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;


    // REST API Endpoints

    @PostMapping
    public ResponseEntity<MessageDTO> sendMessage(
            @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();
        MessageDTO messageDTO = messageService.sendMessage(request, userId);
        log.info("User {} sent a message to conversation {}", userId, request.getConversationId());

        // Optionally, publish to a topic for all participants in the conversation
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + request.getConversationId(),
                messageDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(messageDTO);
    }

    // lấy tin nhắn trong 1 cuộc hội thoại
    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<ApiResponse<?>> getConversationMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        final String methodName = "getConversationMessages";
        log.info("Fetching messages for conversation ID: {}", conversationId);

        try {
            Long userId = userDetails.getUser().getUserID();

            Page<MessageDTO> messages = messageService.getMessages(
                    conversationId,
                    userId,
                    PageRequest.of(page, size, Sort.by("sentAt").descending())
            );

            if (messages.isEmpty()) {
                log.info("No messages found for conversation ID: {}", conversationId);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ApiResponse<>(true, "No messages found", Collections.emptyList()));
            }

            log.info( "Successfully retrieved {} messages", messages.getNumberOfElements());
            return ResponseEntity.ok()
                    .body(new ApiResponse<>(true, "Messages retrieved successfully", messages));

        } catch (AccessDeniedException ex) {
            log.info("Access denied for user {} to conversation {}",
                    userDetails.getUsername(), conversationId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>(false, ex.getMessage()));

        } catch (ResourceNotFoundException ex) {
            log.info("Conversation not found: {}", conversationId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, ex.getMessage()));

        } catch (Exception ex) {
            log.info("Unexpected error: {}", ex.getMessage());
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(false, "An error occurred while processing your request"));
        }
    }

    @PutMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long messageId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();
        messageService.markAsRead(messageId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();
        messageService.deleteMessage(messageId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/conversation/{conversationId}/unread")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();
        Long unreadCount = messageService.getUnreadMessageCount(userId, conversationId);
        return ResponseEntity.ok(unreadCount);
    }


    // WebSocket Endpoints
    @MessageMapping("/message.send")
    @PreAuthorize("isAuthenticated()")
    public void handleSendMessage(
            @Payload SendMessageRequest request,
            Authentication authentication // Sử dụng Authentication thay vì @AuthenticationPrincipal
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUser().getUserID();
        messageService.sendMessage(request, userId);
    }

    @MessageMapping("/message.read/{messageId}")
    @PreAuthorize("isAuthenticated()")
    public void handleReadMessage(
            @DestinationVariable Long messageId,
            Authentication authentication
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUser().getUserID();
        messageService.markAsRead(messageId, userId);
    }

    @MessageMapping("/message.delete/{messageId}")
    public void handleDeleteMessage(@DestinationVariable Long messageId,Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUser().getUserID();
        messageService.deleteMessage(messageId, userId);
    }

    @MessageMapping("/typing.start/{conversationId}")
    @PreAuthorize("isAuthenticated()")
    public void handleStartTyping(
            @DestinationVariable Long conversationId,
            Principal principal) { // Sử dụng Principal
        CustomUserDetails userDetails = (CustomUserDetails) ((Authentication) principal).getPrincipal();
        Long userId = userDetails.getUser().getUserID();
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + conversationId + "/typing",
                Map.of("userId", userId, "typing", true)
        );
    }

    @MessageMapping("/typing.stop/{conversationId}")
    @PreAuthorize("isAuthenticated()")
    public void handleStopTyping(
            @DestinationVariable Long conversationId,
            Principal principal) { // Sử dụng Principal
        CustomUserDetails userDetails = (CustomUserDetails) ((Authentication) principal).getPrincipal();
        Long userId = userDetails.getUser().getUserID();
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + conversationId + "/typing",
                Map.of("userId", userId, "typing", false)
        );
    }

}