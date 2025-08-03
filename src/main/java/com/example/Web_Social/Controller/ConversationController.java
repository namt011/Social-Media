package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Message.ConversationDTO;
import com.example.Web_Social.DTO.Message.ParticipantDTO;
import com.example.Web_Social.Service.ConversationService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    @Autowired
    private ConversationService conversationService;

    @GetMapping
    public ResponseEntity<Page<ConversationDTO>> getConversations(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String type,
            @PageableDefault(size = 20) Pageable pageable) {

        Long userId = userDetails.getUser().getUserID();
        Page<ConversationDTO> conversations = conversationService.getUserConversationsByType(userId, type, pageable);
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/{conversationId}/participants")
    public ResponseEntity<List<ParticipantDTO>> getParticipants(@PathVariable Long conversationId) {
        List<ParticipantDTO> participants = conversationService.getParticipants(conversationId);
        return ResponseEntity.ok(participants);
    }

    @PostMapping("/{conversationId}/important")
    public ResponseEntity<Void> markAsImportant(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long userId = userDetails.getUser().getUserID();
        conversationService.markAsImportant(conversationId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{conversationId}/archive")
    public ResponseEntity<Void> archiveConversation(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long userId = userDetails.getUser().getUserID();
        conversationService.archiveConversation(conversationId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/direct/{userId}")
    public ResponseEntity<ConversationDTO> createDirectConversation(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long currentUserId = userDetails.getUser().getUserID();
        ConversationDTO conversation = conversationService.createDirectConversation(currentUserId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(conversation);
    }

    @PostMapping("/group")
    public ResponseEntity<ConversationDTO> createGroupConversation(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();
        String name = (String) request.get("name");

        // Sửa phần xử lý participantIds
        List<Long> participantIds = ((List<Integer>) request.get("participantIds"))
                .stream()
                .map(Integer::longValue)
                .collect(Collectors.toList());

        if (!participantIds.contains(userId)) {
            participantIds.add(userId);
        }

        ConversationDTO conversation = conversationService.createGroupConversation(name, userId, participantIds);
        return ResponseEntity.status(HttpStatus.CREATED).body(conversation);
    }

    @PostMapping("/{conversationId}/participants")
    public ResponseEntity<Void> addParticipant(
            @PathVariable Long conversationId,
            @RequestBody Map<String, Long> request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();
        Long newParticipantId = request.get("userId");

        conversationService.addParticipant(conversationId, userId, newParticipantId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{conversationId}/participants/{participantId}")
    public ResponseEntity<Void> removeParticipant(
            @PathVariable Long conversationId,
            @PathVariable Long participantId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getUserID();

        conversationService.removeParticipant(conversationId, userId, participantId);
        return ResponseEntity.ok().build();
    }

    private Long getUserIdFromAuthentication(@AuthenticationPrincipal CustomUserDetails userDetails) {
        // Implement this method based on your authentication setup
        // Ví dụ: return ((UserDetails) authentication.getPrincipal()).getUserId();
        return 0L; // Placeholder
    }
}