package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Reacts.CheckLikeStatusRequest;
import com.example.Web_Social.DTO.Reacts.DeleteReactRequestDTO;
import com.example.Web_Social.DTO.Reacts.ReactRequestDTO;
import com.example.Web_Social.Entity.*;
import com.example.Web_Social.Repository.CommentRepository;
import com.example.Web_Social.Repository.PostRepository;
import com.example.Web_Social.Repository.ReactRepository;
import com.example.Web_Social.Repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReactService {
    @Autowired
    private ReactRepository reactsRepository;

    @Autowired
    private UsersRepository userRepository;

    @Autowired
    private PostRepository postsRepository;

    @Autowired
    private CommentRepository commentsRepository;

    public Reacts createReact(ReactRequestDTO reactReqDTO, Long userId) {
        // VALIDATION
        if (reactReqDTO.getPostID() != null && reactReqDTO.getCommentID() != null) {
            throw new IllegalArgumentException("Cannot react to both post and comment at the same time.");
        }
        if (reactReqDTO.getPostID() == null && reactReqDTO.getCommentID() == null) {
            throw new IllegalArgumentException("Reaction must belong to a post or a comment.");
        }

        Reacts react = new Reacts();

        // Lấy user từ userId
        Users user = userRepository.findByIdWithInterests(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Khởi tạo post và comment
        Posts post = null;
        Comments comment = null;

        // Xử lý logic theo từng trường hợp
        if (reactReqDTO.getPostID() != null) {
            post = postsRepository.findById(reactReqDTO.getPostID())
                    .orElseThrow(() -> new RuntimeException("Post not found"));
        } else {
            comment = commentsRepository.findById(reactReqDTO.getCommentID())
                    .orElseThrow(() -> new RuntimeException("Comment not found"));
            // Lấy Post từ Comment (nếu Comment entity có reference tới Post)
            post = comment.getPost();
        }

        // Set giá trị cho React
        react.setUser(user);
        react.setPost(reactReqDTO.getPostID() != null ? post : null); // Chỉ set post nếu react vào post
        react.setComment(reactReqDTO.getCommentID() != null ? comment : null); // Chỉ set comment nếu react vào comment
        react.setKindOfReact(1);
        react.setReactCreateAt(LocalDateTime.now());

        // Lấy chủ đề bài viết (xử lý cả trường hợp react vào comment)
        String postTopic = post.getPostContent();
        String subjectOfThePost = postTopic != null ? postTopic : "";

        // Thêm vào sở thích user (nếu cần)
        if (!subjectOfThePost.isEmpty()) {
            boolean interestExists = user.getInterests().stream()
                    .anyMatch(interest -> interest.getSubject().equals(subjectOfThePost));

            if (!interestExists) {
                UserInterest interest = new UserInterest();
                interest.setSubject(subjectOfThePost);
                interest.setCreatedAt(LocalDateTime.now());
                interest.setUser(user);
                user.getInterests().add(interest);
                userRepository.save(user); // Lưu user để cập nhật interests
            }
        }
        return reactsRepository.save(react);
    }

    public void deleteReact(DeleteReactRequestDTO request, Long userId) {
        if ((request.getPostId() == null && request.getCommentId() == null) ||
                (request.getPostId() != null && request.getCommentId() != null)) {
            throw new IllegalArgumentException("Must provide either postId or commentId, not both");
        }

        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reacts react;
        if (request.getPostId() != null) {
            react = reactsRepository.findByUserAndPost(userId, request.getPostId())
                    .orElseThrow(() -> new RuntimeException("React not found for this post"));
        } else {
            react = reactsRepository.findByUserAndComment(userId, request.getCommentId())
                    .orElseThrow(() -> new RuntimeException("React not found for this comment"));
        }

        reactsRepository.delete(react);
    }

    public boolean checkLikeStatus(CheckLikeStatusRequest request, Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if ((request.getPostId() != null && request.getCommentId() != null) ||
                (request.getPostId() == null && request.getCommentId() == null)) {
            throw new IllegalArgumentException("Must provide either postId or commentId");
        }

        if (request.getPostId() != null) {
            return reactsRepository.existsByUserAndPost_PostID(user, request.getPostId());
        } else {
            return reactsRepository.existsByUserAndComment_CommentID(user, request.getCommentId());
        }
    }

    public Map<Long, Boolean> getLikeStatusForComments(Long userId, List<Long> commentIds) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return reactsRepository.findByUserAndComments(user, commentIds)
                .stream()
                .collect(Collectors.toMap(
                        react -> react.getComment().getCommentID(),
                        react -> true
                ));
    }

}
