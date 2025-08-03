package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Comments.CommentDTO;
import com.example.Web_Social.DTO.Comments.CommentResponse;
import com.example.Web_Social.DTO.Comments.CreateCommentRequest;
import com.example.Web_Social.DTO.Users.UserDTO;
import com.example.Web_Social.Entity.Comments;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.CommentRepository;
import com.example.Web_Social.Repository.PostRepository;
import com.example.Web_Social.Repository.ReactRepository;
import com.example.Web_Social.Repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ReactRepository reactRepository;
    private final UsersRepository userRepository;
    private final PostRepository postRepository;
    private final ReactService reactService;

    // Lấy comment gốc của post (phân trang)
    public Page<CommentDTO> getRootCommentsByPost(Long postId, Pageable pageable, Long currentUserId) {
        Page<Comments> rootComments = commentRepository.findRootCommentsByPostId(postId, pageable);

        List<Long> commentIds = rootComments.getContent().stream()
                .map(Comments::getCommentID)
                .collect(Collectors.toList());

        Map<Long, Long> reactCountMap = getReactCountMap(commentIds);
        Map<Long, Boolean> likeStatusMap = getLikeStatusMap(commentIds, currentUserId);

        return rootComments.map(comment -> {
            CommentDTO dto = convertToDTO(comment);
            dto.setReactCount(reactCountMap.getOrDefault(comment.getCommentID(), 0L));
            dto.setLiked(likeStatusMap.getOrDefault(comment.getCommentID(), false));

            long totalReplies = commentRepository.countByRootCommentId(comment.getCommentID());
            dto.setReplyCount(totalReplies);
            return dto;
        });
    }

    public Page<CommentDTO> getAllDescendants(Long rootCommentId, Pageable pageable, Long currentUserId) {
        Page<Comments> comments = commentRepository.findAllByRootCommentId(rootCommentId, pageable);

        List<Long> commentIds = comments.getContent().stream()
                .map(Comments::getCommentID)
                .collect(Collectors.toList());

        Map<Long, Long> reactCountMap = getReactCountMap(commentIds);
        Map<Long, Boolean> likeStatusMap = getLikeStatusMap(commentIds, currentUserId);

        List<Long> parentCommentIds = comments.getContent().stream()
                .map(c -> c.getParentComment() != null ? c.getParentComment().getCommentID() : null)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Users> parentUsers = commentRepository.findAllById(parentCommentIds)
                .stream()
                .collect(Collectors.toMap(
                        Comments::getCommentID,
                        Comments::getUser
                ));

        List<CommentDTO> dtos = comments.getContent().stream().map(c -> {
            CommentDTO dto = convertToDTO(c);
            dto.setReactCount(reactCountMap.getOrDefault(c.getCommentID(), 0L));
            dto.setLiked(likeStatusMap.getOrDefault(c.getCommentID(), false));

            if (c.getParentComment() != null) {
                Users parentUser = parentUsers.get(c.getParentComment().getCommentID());
                dto.setReplyToUser(convertToUserDTO(parentUser));
            }
            return dto;
        }).collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, comments.getTotalElements());
    }

    @Transactional
    public CommentResponse createComment(CreateCommentRequest request, Long userId) {
        // Validate user
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate post
        Posts post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        Comments newComment = new Comments();
        newComment.setUser(user);
        newComment.setPost(post);
        newComment.setCommentContent(request.getContent());
        newComment.setCommentCreateAt(LocalDateTime.now());

        // Handle parent comment logic
        if (request.getParentCommentId() != null) {
            Comments parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment not found"));

            newComment.setParentComment(parentComment);

            // Logic mới cho rootCommentId
            if (parentComment.getRootCommentId() == null) {
                // Parent là comment gốc => set rootCommentId = parent's ID
                newComment.setRootCommentId(parentComment.getCommentID());
            } else {
                // Parent là reply => kế thừa rootCommentId từ parent
                newComment.setRootCommentId(parentComment.getRootCommentId());
            }
        } else {
            // Comment gốc: rootCommentId = null
            newComment.setRootCommentId(null);
        }

        Comments savedComment = commentRepository.save(newComment);
        return convertToResponse(savedComment);
    }

    private CommentResponse convertToResponse(Comments comment) {
        CommentResponse response = new CommentResponse();
        response.setCommentId(comment.getCommentID());
        response.setContent(comment.getCommentContent());
        response.setCreatedAt(comment.getCommentCreateAt());
        response.setParentCommentId(comment.getParentComment() != null ?
                comment.getParentComment().getCommentID() : null);
        response.setRootCommentId(comment.getRootCommentId());
        response.setUser(convertToUserDTO(comment.getUser()));
        response.setCreatedAt(comment.getCommentCreateAt());

        // Add replyToUser info if it's a reply
        if (comment.getParentComment() != null) {
            response.setReplyToUser(convertToUserDTO(comment.getParentComment().getUser()));
        }
        return response;
    }

    private Map<Long, Boolean> getLikeStatusMap(List<Long> commentIds, Long userId) {
        if (userId == null || commentIds.isEmpty()) return Collections.emptyMap();

        return reactService.getLikeStatusForComments(userId, commentIds);
    }

    private Page<CommentDTO> convertToCommentPage(Page<Comments> commentsPage) {
        List<Long> commentIds = commentsPage.getContent().stream()
                .map(Comments::getCommentID)
                .collect(Collectors.toList());

        Map<Long, Long> reactCountMap = getReactCountMap(commentIds);

        List<CommentDTO> dtos = commentsPage.getContent().stream()
                .map(comment -> {
                    CommentDTO dto = convertToDTO(comment);
                    dto.setReactCount(reactCountMap.getOrDefault(comment.getCommentID(), 0L));

                    // Thêm thông tin người được reply nếu có
                    if (comment.getParentComment() != null) {
                        dto.setReplyToUser(convertToUserDTO(comment.getParentComment().getUser()));
                    }

                    return dto;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, commentsPage.getPageable(), commentsPage.getTotalElements());
    }

    private CommentDTO convertToDTO(Comments comment) {
        CommentDTO dto = new CommentDTO();
        dto.setCommentId(comment.getCommentID());
        dto.setContent(comment.getCommentContent());
        dto.setUser(convertToUserDTO(comment.getUser()));
        dto.setParentCommentId(comment.getParentComment() != null ?
                comment.getParentComment().getCommentID() : null);
        dto.setRootCommentId(comment.getRootCommentId());
        dto.setCommentCreateAt(comment.getCommentCreateAt());
        return dto;
    }

    private UserDTO convertToUserDTO(Users user) {
        if (user == null) return null;

        UserDTO userDTO = new UserDTO();
        userDTO.setUserId(user.getUserID());
        userDTO.setFirstName(user.getUserFirstName());
        userDTO.setLastName(user.getUserLastName());
        userDTO.setAvatar(user.getUserImageAvatar());
        return userDTO;
    }

    private Map<Long, Long> getReactCountMap(List<Long> commentIds) {
        if (commentIds.isEmpty()) return Collections.emptyMap();

        return reactRepository.countReactsByCommentIds(commentIds).stream()
                .collect(Collectors.toMap(
                        arr -> (Long) arr[0],
                        arr -> (Long) arr[1]
                ));
    }

    private long getReactCountForSingleComment(Long commentId) {
        return reactRepository.countByCommentCommentID(commentId);
    }
}