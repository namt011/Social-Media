package com.example.Web_Social.DTO.Notification;


import com.example.Web_Social.Entity.Notification.NotificationType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Getter
@Setter
public class NotificationDTO {
    private Long notificationID;
    private NotificationType type;
    private String content;
    private boolean isRead;
    private LocalDateTime createdAt;

    // Thông tin người dùng liên quan
    private BasicUserDTO relatedUser;

    // Thông tin bài viết/comment liên quan
    private BasicPostDTO post;
    private BasicCommentDTO comment;

    private BasicReportActionDTO reportAction;

    private BasicGroupDTO group;

    @Data
    public static class BasicGroupDTO {
        private Long groupID;
        private String name;
        private String coverUrl;
    }

    @Data
    public static class BasicUserDTO {
        private Long userID;
        private String fullName;
        private String avatarUrl;
    }

    @Data
    public static class BasicPostDTO {
        private Long postID;
        private String contentPreview;
    }

    @Data
    public static class BasicCommentDTO {
        private Long commentID;
        private String contentPreview;
    }

    @Data
    public static class BasicReportActionDTO {
        private String action;
        private String targetType;
    }
}