package com.example.Web_Social.Controller;

import com.example.Web_Social.Entity.Conversation;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Repository.ConversationRepository;
import com.example.Web_Social.Repository.UsersRepository;
import com.example.Web_Social.Security.JwtTokenProvider;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
public class TypingController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MessageMapping("/typing")
    public void handleTypingEvent(
            @Header("simpSessionAttributes") Map<String, Object> sessionAttributes,
            TypingPayload payload
    ) {

        log.info("Received typing event: {}", payload); // Thêm dòng này
        // Lấy thông tin người dùng từ session
        String token = (String) sessionAttributes.get("token");
        Long userId = jwtTokenProvider.getUserIdFromJWT(token);

        // Kiểm tra người dùng có trong conversation không
        Conversation conversation = conversationRepository.findById(payload.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        boolean isParticipant = conversation.getParticipants().stream()
                .anyMatch(p -> p.getUser().getUserID().equals(userId));

        if (isParticipant) {
            // Tạo payload response
            Map<String, Object> response = new HashMap<>();
            response.put("conversationId", payload.getConversationId());
            response.put("userId", userId);
            response.put("isTyping", payload.isTyping());

            // Gửi thông báo đến tất cả thành viên trong conversation
            messagingTemplate.convertAndSend(
                    "/topic/conversation/" + payload.getConversationId() + "/typing",
                    response
            );
        }
    }

    public static class TypingPayload {
        private Long conversationId;

        @JsonProperty("isTyping") // Ánh xạ trường JSON "isTyping" vào thuộc tính này
        private boolean typing;

        // Getter/Setter đúng chuẩn Java Bean
        public Long getConversationId() {
            return conversationId;
        }

        public void setConversationId(Long conversationId) {
            this.conversationId = conversationId;
        }

        public boolean isTyping() {
            return typing;
        }

        public void setTyping(boolean typing) {
            this.typing = typing;
        }
    }
}