package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.DTO.Media.MediaDTO;
import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Entity.Posts;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class GroupPostDTO {
    private Long postID;
    private String content;
    private Long authorID;
    private String authorName;
    private String authorAvatar;
    private LocalDateTime createdAt;
    private MediaDTO media;
    private int likeCount;
    private int commentCount;
    private boolean isLikedByCurrentUser;
    private Long groupID;
    private String groupName;
    private String coverImg;

    public static GroupPostDTO fromEntity(Posts post, Long currentUserId) {
        GroupPostDTO dto = new GroupPostDTO();
        dto.setPostID(post.getPostID());
        dto.setContent(post.getPostContent());
        dto.setAuthorID(post.getUser().getUserID());
        dto.setAuthorName(post.getUser().getUserLastName()+" "+ post.getUser().getUserFirstName());
        dto.setAuthorAvatar(post.getUser().getUserImageAvatar());
        dto.setCreatedAt(post.getPostCreateAt());

        // Xử lý media
        MediaDTO mediaDTO = new MediaDTO(); // Đã tự động khởi tạo images và videos rỗng
        if (post.getMedia() != null) {
            for (Media media : post.getMedia()) {
                if (media.getType() == null) continue; // Bỏ qua nếu không có type

                String mediaType = media.getType().toLowerCase();
                String url = media.getUrl();

                if (url == null || url.isEmpty()) continue; // Bỏ qua nếu không có URL

                if (mediaType.contains("image")) {
                    mediaDTO.getImages().add(url);
                } else if (mediaType.contains("video")) {
                    mediaDTO.getVideos().add(url);
                }
            }
        }
        dto.setMedia(mediaDTO);

        // Assuming there are methods to count likes and comments
        dto.setLikeCount(post.getReacts().size());
        dto.setCommentCount(post.getComments().size());

        // Check if current user has liked the post
        dto.setLikedByCurrentUser(post.getReacts().stream()
                .anyMatch(like -> like.getUser().getUserID().equals(currentUserId)));

        // Group information
        if (post.getGroup() != null) {
            dto.setGroupID(post.getGroup().getGroupID());
            dto.setGroupName(post.getGroup().getName());
            dto.setCoverImg(post.getGroup().getCoverImg());
        }

        return dto;
    }
}