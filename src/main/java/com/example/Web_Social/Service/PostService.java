package com.example.Web_Social.Service;

import com.example.Web_Social.Component.PostsSpecification;
import com.example.Web_Social.DTO.Media.MediaDTO;
import com.example.Web_Social.DTO.Media.MediaRequest;
import com.example.Web_Social.DTO.Posts.PostCreateDTO;
import com.example.Web_Social.DTO.Posts.PostDTO;
import com.example.Web_Social.DTO.Posts.PostUpdateDTO;
import com.example.Web_Social.DTO.Users.UserToPostDTO;
import com.example.Web_Social.DTO.Posts.PostAdminDTO;
import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.UnauthorizedException;
import com.example.Web_Social.Repository.*;
import com.example.Web_Social.Service.User.UserInterestService;
import com.example.Web_Social.Service.Exception.PostNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ReactRepository reactRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private MediaRepository mediaRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private UserInterestService userInterestService;

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private ReportRepository reportRepository;

    public PostDTO getPostById(Long id, Long currentUserId) {
        Posts post = postRepository.findByPostIDAndPrivacyNot(id, "deleted")
                .orElseThrow(() -> new PostNotFoundException(id)); // Đúng vì Optional có orElseThrow()
        return mapToDTO(post, currentUserId);
    }

    public void deletePost(Long postId, Long userId) {
        Posts post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId)); // Sử dụng findById mặc định

        if (!post.getUser().getUserID().equals(userId)) {
            throw new UnauthorizedException("User not authorized to delete this post");
        }

        post.setPrivacy("deleted");
        postRepository.save(post);
    }

    public Page<PostDTO> getPostsByUserId(Long userID, Long currentUserId, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "postCreateAt")
        );
        // Thêm điều kiện privacy không phải 'deleted'
        Page<Posts> postsPage = postRepository.findByUserUserIDAndPrivacyNot(userID, "deleted", sortedPageable);
        return postsPage.map(post -> mapToDTO(post, currentUserId));
    }

    public PostDTO createPost(PostCreateDTO createPostDTO, Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Tạo bài viết mới
        Posts post = new Posts();
        post.setPostContent(createPostDTO.getPostContent());
        post.setUser(user);
        post.setPostCreateAt(LocalDateTime.now());  // Thêm thời gian tạo
        post.setSubjectOfThePost(createPostDTO.getSubjectOfThePost());
        post.setPrivacy(createPostDTO.getPrivacy());

        // Kiểm tra nếu có sharedPostId
        if (createPostDTO.getSharedPostId() != null) {
            Posts sharedPost = postRepository.findById(createPostDTO.getSharedPostId())
                    .orElseThrow(() -> new IllegalArgumentException("Shared Post not found with ID: " + createPostDTO.getSharedPostId()));
            post.setSharedPost(sharedPost);
        }

        // Lưu bài viết vào cơ sở dữ liệu
        Posts savedPost = postRepository.save(post);

        // Lưu media nếu có
        List<MediaRequest> mediaRequests = createPostDTO.getMediaRequests();
        if (mediaRequests != null) {
            for (MediaRequest mediaRequest : mediaRequests) {
                Media media = new Media();
                media.setUrl(mediaRequest.getUrl());
                media.setType(mediaRequest.getType());
                media.setPost(savedPost);

                // Lưu media vào database
                mediaRepository.save(media);
            }
        }
        return mapToDTO(savedPost, userId);
    }

    public Page<PostDTO> getSharedPosts(Long userId, Pageable pageable) {
        Page<Posts> postsPage = postRepository.findByUserUserIDAndSharedPostIsNotNull(userId, pageable);
        return postsPage.map(post -> mapToDTO(post, userId));
    }

    public Page<PostDTO> getLikedPosts(Long userId, Pageable pageable) {
        Page<Posts> postsPage = reactRepository.findLikedPostsByUser(userId, pageable);
        return postsPage.map(post -> mapToDTO(post, userId));
    }

    public Page<PostDTO> getFriendsPosts(Long userId, Pageable pageable) {
        List<Long> friendIds = friendshipRepository.findFriendUserIds(userId);
        if (friendIds.isEmpty()) {
            return Page.empty(pageable);
        }
        List<String> allowedPrivacy = Arrays.asList("public", "friends");
        Page<Posts> postsPage = postRepository.findByUserUserIDInAndPrivacyIn(friendIds, allowedPrivacy, pageable);
        return postsPage.map(post -> mapToDTO(post, userId));
    }

    public Page<PostDTO> getAllPostsPaginated(int page, int limit, Long userID) {
        Pageable pageable = PageRequest.of(page, limit, Sort.unsorted());

        // Lấy bài viết theo thuật toán gợi ý
        return getRecommendedPosts(userID, page, limit);
    }


    public Page<PostDTO> getRecommendedPosts(Long userId, int page, int limit) {
        // Phân tích sở thích người dùng
        Set<String> interests = userInterestService.analyzeUserInterests(userId);
        Set<String> subjects = (interests == null || interests.isEmpty()) ? null : interests;

        Pageable pageable = PageRequest.of(page, limit, Sort.unsorted());

        Page<Posts> postsPage;
        if (interests.isEmpty()) {
            // Fallback: Lấy bài viết phổ biến nếu không có sở thích
            postsPage = postRepository.findPopularPosts(pageable);
        } else {
            // Lấy bài viết theo sở thích
            Specification<Posts> spec = PostsSpecification.findRecommendedPosts(subjects,userId);
            postsPage = postRepository.findAll(spec, pageable);
        }

       return postsPage.map(post -> mapToDTO(post, userId));
    }

    public Page<PostDTO> getSharedPostsByUserId(Long targetUserId, Long currentUserId, Pageable pageable) {
        Page<Posts> postsPage = postRepository.findSharedPostsByUserAndVisibility(targetUserId, currentUserId, pageable);
        return postsPage.map(post -> mapToDTO(post, currentUserId));
    }

    public PostDTO updatePost(Long postId, PostUpdateDTO updatePostDTO, Long userId) {
        // Fetch the post to be updated
        Posts post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));

        // Check if the user is authorized to update this post
        if (!post.getUser().getUserID().equals(userId)) {
            throw new UnauthorizedException("User not authorized to update this post");
        }

        // Update the post fields
        if (updatePostDTO.getSubjectOfThePost() != null) {
            post.setSubjectOfThePost(updatePostDTO.getSubjectOfThePost());
        }

        if (updatePostDTO.getPostContent() != null) {
            post.setPostContent(updatePostDTO.getPostContent());
        }

        if (updatePostDTO.getPrivacy() != null) {
            post.setPrivacy(updatePostDTO.getPrivacy());
        }

        // Save the updated post
        Posts updatedPost = postRepository.save(post);

        // Handle media updates if provided
        List<MediaRequest> mediaRequests = updatePostDTO.getMediaRequests();
        if (mediaRequests != null) {
            // Remove existing media
            List<Media> existingMedia = mediaRepository.findByPost(post);
            for (Media media : existingMedia) {
                mediaRepository.delete(media);
            }

            // Add new media
            for (MediaRequest mediaRequest : mediaRequests) {
                Media media = new Media();
                media.setUrl(mediaRequest.getUrl());
                media.setType(mediaRequest.getType());
                media.setPost(updatedPost);

                // Save the new media
                mediaRepository.save(media);
            }
        }

        // Map and return the updated post
        return mapToDTO(updatedPost, userId);
    }

    public Page<PostAdminDTO> getPostsForAdmin(Long postId, Long userId, Pageable pageable) {
        Page<Posts> posts = postRepository.findPostsForAdmin(postId, userId, pageable);

        return posts.map(post -> {
            Long reportCount = reportRepository.countByReportedPost(post);
            PostAdminDTO dto = PostAdminDTO.fromEntity(post, reportCount);
            // Convert int to Long using Long.valueOf()
            dto.setReactCount((long) reactRepository.countByPost(post));
            dto.setCommentCount((long) commentRepository.countByPost(post));
            return dto;
        });
    }

    public void deletePostByAdmin(Long postId) {
        Posts post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));
        post.setPrivacy("deleted");
        postRepository.save(post);
    }

    public void restorePost(Long postId) {
        Posts post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));
        post.setPrivacy("public"); // or original privacy if tracked
        postRepository.save(post);
    }

    private PostDTO mapToDTO(Posts post,Long currentUserId) {
        PostDTO dto = new PostDTO();
        dto.setPostID(post.getPostID());

        // Map user information
        UserToPostDTO userDTO = mapToUserDTO(post.getUser());
        dto.setUser(userDTO);

        dto.setOwner(post.getUser().getUserID().equals(currentUserId));

        // Format timestamp
        dto.setPostCreateAt(post.getPostCreateAt());
        dto.setPostContent(post.getPostContent());
        dto.setSubjectOfThePost(post.getSubjectOfThePost());
        dto.setPrivacy(post.getPrivacy());

        // Count likes and shares
        dto.setLikesCount(reactRepository.countByPost(post));
        dto.setCommentCount(commentRepository.countByPost(post));

        Users currentUser = usersRepository.findById(currentUserId).orElse(null);
        boolean isLiked = currentUser != null &&
                reactRepository.existsByUserAndPost_PostID(currentUser, post.getPostID());
        dto.setLiked(isLiked);

        // Map media
        MediaDTO mediaDTO = mapToMediaDTO(post);
        dto.setMedia(mediaDTO);

        // Map shared post if exists, but only one level deep
        if (post.getSharedPost() != null) {
            PostDTO sharedPostDTO = new PostDTO();
            Posts sharedPost = post.getSharedPost();

            sharedPostDTO.setPostID(sharedPost.getPostID());
            sharedPostDTO.setUser(mapToUserDTO(sharedPost.getUser()));
            sharedPostDTO.setPostCreateAt(sharedPost.getPostCreateAt());
            sharedPostDTO.setPostContent(sharedPost.getPostContent());
            sharedPostDTO.setSubjectOfThePost(sharedPost.getSubjectOfThePost());
            sharedPostDTO.setPrivacy(sharedPost.getPrivacy());
            sharedPostDTO.setLikesCount(reactRepository.countByPost(sharedPost));
            sharedPostDTO.setCommentCount(commentRepository.countByPost(sharedPost));
            sharedPostDTO.setMedia(mapToMediaDTO(sharedPost));
            sharedPostDTO.setSharedPost(null); // Không map shared post của shared post

            dto.setSharedPost(sharedPostDTO);
        } else {
            dto.setSharedPost(null);
        }

        return dto;
    }

    private UserToPostDTO mapToUserDTO(Users user) {
        UserToPostDTO userDTO = new UserToPostDTO();
        userDTO.setUserID(user.getUserID());

        //first and last name
        userDTO.setUserFirstName(user.getUserFirstName());
        userDTO.setUserLastName(user.getUserLastName());

        userDTO.setUserImageAvatar(user.getUserImageAvatar() != null ? user.getUserImageAvatar() : "");
        return userDTO;
    }

    private MediaDTO mapToMediaDTO(Posts post) {
        MediaDTO mediaDTO = new MediaDTO();
        List<String> images = new ArrayList<>();
        List<String> videos = new ArrayList<>();

        // Get all media for this post
        List<Media> mediaList = mediaRepository.findByPost(post);

        // Separate images and videos
        for (Media media : mediaList) {
            if ("image".equalsIgnoreCase(media.getType())) {
                images.add(media.getUrl());
            } else if ("video".equalsIgnoreCase(media.getType())) {
                videos.add(media.getUrl());
            }
        }

        mediaDTO.setImages(images);
        mediaDTO.setVideos(videos);
        return mediaDTO;
    }



    public Page<PostDTO> searchPosts(String query, Long currentUserId, Pageable pageable) {
        Page<Posts> postsPage = postRepository.searchPosts(query, pageable);
        return postsPage.map(post -> mapToDTO(post, currentUserId)); // Sử dụng lambda để truyền currentUserId
    }
}
