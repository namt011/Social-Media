package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Notification.NotificationDTO;
import com.example.Web_Social.Entity.*;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.NotificationRepository;
import com.example.Web_Social.Repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UsersRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Transactional
    public void createFriendRequestNotification(Users receiver, Users sender) {
        Notification notification = new Notification();
        notification.setUser(receiver);
        notification.setType(Notification.NotificationType.FRIEND_REQUEST);
        notification.setContent(sender.getUserFirstName() + " đã gửi lời mời kết bạn");
        notification.setRelatedUser(sender);
        notificationRepository.save(notification);
    }

    @Transactional
    public void createFriendResponseNotification(Users receiver, Users sender, boolean isAccepted) {
        Notification notification = new Notification();
        notification.setUser(receiver); // Gửi đến người gửi lời mời ban đầu
        notification.setType(isAccepted
                ? Notification.NotificationType.FRIEND_ACCEPTED
                : Notification.NotificationType.FRIEND_DECLINED
        );
        notification.setContent(sender.getUserFirstName() + (isAccepted
                ? " đã chấp nhận"
                : " đã từ chối") + " lời mời kết bạn của bạn"
        );
        notification.setRelatedUser(sender); // Liên kết với người phản hồi
        notificationRepository.save(notification);
    }


    // Lấy tất cả thông báo của user
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getUserNotificationsWithPagination(Long userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByUserUserIDOrderByCreatedAtDesc(userId, pageable);
        return notifications.map(this::convertToDTO);
    }

    // Đánh dấu đã đọc
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getUser().getUserID().equals(userId)) {
            throw new SecurityException("Unauthorized access to notification");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    // Đánh dấu tất cả đã đọc
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    // Xóa thông báo
    @Transactional
    public void deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getUser().getUserID().equals(userId)) {
            throw new SecurityException("Unauthorized deletion attempt");
        }

        notificationRepository.delete(notification);
    }

    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Long userId) {
        return notificationRepository.countByUserUserIDAndIsReadFalse(userId);
    }

    // Tạo thông báo (dùng trong các service khác)
    @Transactional
    public void createNotification(
            Long userId,
            Notification.NotificationType type,
            Users relatedUser,
            Posts post,
            Comments comment
    ) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setRelatedUser(relatedUser);
        notification.setPost(post);
        notification.setComment(comment);
        notification.setContent(generateNotificationContent(type, relatedUser));

        notificationRepository.save(notification);
    }

    private String generateNotificationContent(
            Notification.NotificationType type,
            Users relatedUser
    ) {
        String userName = relatedUser.getUserLastName() + " " + relatedUser.getUserFirstName();
        return switch (type) {
            case POST_LIKE -> userName + " đã thích bài viết của bạn";
            case COMMENT -> userName + " đã bình luận về bài viết của bạn";
            case FRIEND_REQUEST -> userName + " đã gửi lời mời kết bạn";
            case FRIEND_ACCEPTED -> userName + " đã chấp nhận lời mời kết bạn";
            case REPLY -> userName + " đã trả lời bình luận của bạn";
            default -> "Bạn có thông báo mới";
        };
    }

    // Trong NotificationService
    @Transactional
    public void createReportActionNotification(
            Users receiver,
            Users resolvedBy,
            String action,
            Posts post,
            Comments comment,
            Group group,
            String customMessage
    ) {
        Notification notification = new Notification();
        notification.setUser(receiver);
        notification.setType(Notification.NotificationType.REPORT_ACTION);
        notification.setRelatedUser(resolvedBy);
        notification.setPost(post);
        notification.setComment(comment);
        notification.setGroup(group);
        notification.setReportActionType(action.toUpperCase().trim());

        String content = customMessage != null ? customMessage :
                generateAutoMessage(action, post, comment, group);

        notification.setContent(content);
        notificationRepository.save(notification);
    }

    private String generateAutoMessage(String action, Posts post, Comments comment, Group group) {
        String targetType = resolveTargetType(post, comment, group);
        String actionText = translateAction(action);
        return String.format("%s của bạn đã bị %s", targetType, actionText);
    }

    private String resolveTargetType(Posts post, Comments comment, Group group) {
        if (post != null) return "Bài viết";
        if (comment != null) return "Bình luận";
        if (group != null) return "Nhóm";
        return "Tài khoản";
    }


    private String translateAction(String action) {
        // Ánh xạ cả các từ khóa tiếng Việt
        return switch (action.toLowerCase()) {
            case "xóa", "delete" -> "xóa"; // Đã sửa để nhận diện "delete"
            case "cảnh cáo", "warn" -> "cảnh cáo";
            case "tạm đình chỉ", "tạm ngưng", "suspend" -> "tạm đình chỉ";
            default -> "unknown";
        };
    }

    // Chuyển đổi Entity sang DTO
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();

        // Map các trường cơ bản
        dto.setNotificationID(notification.getNotificationID());
        dto.setType(notification.getType());
        dto.setContent(notification.getContent());
        dto.setRead(notification.isRead());
        dto.setCreatedAt(notification.getCreatedAt());

        // Map related user
        if (notification.getRelatedUser() != null) {
            dto.setRelatedUser(mapUserToBasicDTO(notification.getRelatedUser()));
        }

        // Map post
        if (notification.getPost() != null) {
            dto.setPost(mapPostToBasicDTO(notification.getPost()));
        }

        // Map comment
        if (notification.getComment() != null) {
            dto.setComment(mapCommentToBasicDTO(notification.getComment()));
        }

        if (notification.getGroup() != null) {
            dto.setGroup(mapGroupToBasicDTO(notification.getGroup()));
        }


        if (notification.getType() == Notification.NotificationType.REPORT_ACTION) {
            NotificationDTO.BasicReportActionDTO reportActionDTO = new NotificationDTO.BasicReportActionDTO();

            // Xác định targetType
            String targetType = "USER";
            if (notification.getPost() != null) {
                targetType = "POST";
            } else if (notification.getComment() != null) {
                targetType = "COMMENT";
            } else if (notification.getGroup() != null) {
                targetType = "GROUP";
            }
            reportActionDTO.setTargetType(targetType);

            // Lấy action trực tiếp từ entity
            reportActionDTO.setAction(notification.getReportActionType());
            dto.setReportAction(reportActionDTO);
        }

        return dto;
    }



    private NotificationDTO.BasicGroupDTO mapGroupToBasicDTO(Group group) {
        NotificationDTO.BasicGroupDTO dto = new NotificationDTO.BasicGroupDTO();
        dto.setGroupID(group.getGroupID());
        dto.setName(group.getName());
        dto.setCoverUrl(group.getCoverImg());
        return dto;
    }

    private String extractActionFromContent(String content) {
        try {
            // Pattern để tìm các từ khóa action
            Pattern pattern = Pattern.compile("(xóa|cảnh cáo|tạm đình chỉ|tạm ngưng|xử lý)");
            Matcher matcher = pattern.matcher(content);
            return matcher.find() ? matcher.group(1) : "unknown";
        } catch (Exception e) {
            return "unknown";
        }
    }

    private NotificationDTO.BasicUserDTO mapUserToBasicDTO(Users user) {
        NotificationDTO.BasicUserDTO userDTO = new NotificationDTO.BasicUserDTO();
        userDTO.setUserID(user.getUserID());
        userDTO.setFullName(user.getUserLastName() + " " + user.getUserFirstName());
        userDTO.setAvatarUrl(user.getUserImageAvatar());
        return userDTO;
    }

    private NotificationDTO.BasicPostDTO mapPostToBasicDTO(Posts post) {
        NotificationDTO.BasicPostDTO postDTO = new NotificationDTO.BasicPostDTO();
        postDTO.setPostID(post.getPostID());
        String content = post.getPostContent();
        postDTO.setContentPreview(content != null && content.length() > 50
                ? content.substring(0, 47) + "..."
                : content);
        return postDTO;
    }

    private NotificationDTO.BasicCommentDTO mapCommentToBasicDTO(Comments comment) {
        NotificationDTO.BasicCommentDTO commentDTO = new NotificationDTO.BasicCommentDTO();
        commentDTO.setCommentID(comment.getCommentID());
        String content = comment.getCommentContent();
        commentDTO.setContentPreview(content != null && content.length() > 50
                ? content.substring(0, 47) + "..."
                : content);
        return commentDTO;
    }
}