package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Group.GroupPostDTO;
import com.example.Web_Social.DTO.Group.GroupPostRequest;
import com.example.Web_Social.DTO.Media.MediaRequest;
import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.AccessDeniedException;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupPostService {
    private final PostRepository postsRepository;
    private final GroupRepository groupRepository;
    private final UsersRepository usersRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MediaRepository mediaRepository;

    // Tạo bài viết trong nhóm
    @Transactional
    public GroupPostDTO createGroupPost(Long groupId, GroupPostRequest request, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Users currentUser = usersRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Kiểm tra xem người dùng có phải là thành viên của nhóm không
        boolean isMember = groupMemberRepository.findByGroupAndUser(group, currentUser).isPresent();
        if (!isMember) {
            throw new AccessDeniedException("You must be a member of the group to create posts");
        }

        Posts post = new Posts();
        post.setPostContent(request.getContent());
        post.setUser(currentUser);
        post.setGroup(group);
        post.setPostCreateAt(LocalDateTime.now());

        // Xử lý media nếu có
        if (request.getMediaIds() != null && !request.getMediaIds().isEmpty()) {
            List<Media> mediaList = new ArrayList<>();

            for (MediaRequest mediaRequest : request.getMediaIds()) {
                Media media = new Media();
                media.setUrl(mediaRequest.getUrl()); // Set link
                media.setType(mediaRequest.getType()); // Set type
                media.setPost(post);
                mediaList.add(media);
            }

            post.setMedia(mediaList);
            mediaRepository.saveAll(mediaList); // Lưu danh sách media
        }

        Posts savedPost = postsRepository.save(post);
        return GroupPostDTO.fromEntity(savedPost, currentUserId);
    }

    // Cập nhật bài viết trong nhóm
    @Transactional
    public GroupPostDTO updateGroupPost(Long groupId, Long postId, GroupPostRequest request, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Posts post = postsRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        // Kiểm tra xem bài viết có thuộc về nhóm không
        if (!post.getGroup().getGroupID().equals(groupId)) {
            throw new ResourceNotFoundException("Post not found in this group");
        }

        // Kiểm tra quyền: chỉ tác giả hoặc admin/mod của nhóm mới có thể cập nhật bài viết
        if (!post.getUser().getUserID().equals(currentUserId) &&
                !groupMemberRepository.isUserAdminOrModerator(groupId, currentUserId)) {
            throw new AccessDeniedException("You don't have permission to update this post");
        }

        post.setPostContent(request.getContent());

        // Xử lý media nếu có
        if (request.getMediaIds() != null) {
            // Xóa media cũ liên kết với post
            List<Media> existingMedia = post.getMedia();
            existingMedia.forEach(media -> media.setPost(null));
            mediaRepository.deleteAll(existingMedia); // Hoặc set post = null tùy logic

            // Tạo media mới từ request
            List<Media> newMediaList = new ArrayList<>();
            for (MediaRequest mediaRequest : request.getMediaIds()) {
                Media media = new Media();
                media.setUrl(mediaRequest.getUrl());
                media.setType(mediaRequest.getType());
                media.setPost(post);
                newMediaList.add(media);
            }

            // Lưu media mới
            mediaRepository.saveAll(newMediaList);
            post.setMedia(newMediaList);
        }

        Posts updatedPost = postsRepository.save(post);
        return GroupPostDTO.fromEntity(updatedPost, currentUserId);
    }

    // Xóa bài viết trong nhóm
    @Transactional
    public void deleteGroupPost(Long groupId, Long postId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Posts post = postsRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        // Kiểm tra xem bài viết có thuộc về nhóm không
        if (!post.getGroup().getGroupID().equals(groupId)) {
            throw new ResourceNotFoundException("Post not found in this group");
        }

        // Kiểm tra quyền: chỉ tác giả hoặc admin/mod của nhóm mới có thể xóa bài viết
        if (!post.getUser().getUserID().equals(currentUserId) &&
                !groupMemberRepository.isUserAdminOrModerator(groupId, currentUserId)) {
            throw new AccessDeniedException("You don't have permission to delete this post");
        }

        postsRepository.delete(post);
    }

    // Lấy danh sách bài viết trong nhóm
    @Transactional(readOnly = true)
    public Page<GroupPostDTO> getGroupPosts(Long groupId, Pageable pageable, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        // Kiểm tra quyền truy cập nếu nhóm là private
        if (group.getPrivacy() == Group.GroupPrivacy.PRIVATE) {
            boolean isMember = groupMemberRepository.findByGroupAndUser(group,
                    usersRepository.getReferenceById(currentUserId)).isPresent();

            if (!isMember) {
                throw new AccessDeniedException("You don't have permission to view posts in this group");
            }
        }

        Page<Posts> posts = postsRepository.findByGroupOrderByPostCreateAtDesc(group, pageable);
        return posts.map(post -> GroupPostDTO.fromEntity(post, currentUserId));
    }

    // Lấy chi tiết một bài viết trong nhóm
    @Transactional(readOnly = true)
    public GroupPostDTO getGroupPostById(Long groupId, Long postId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Posts post = postsRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        // Kiểm tra xem bài viết có thuộc về nhóm không
        if (!post.getGroup().getGroupID().equals(groupId)) {
            throw new ResourceNotFoundException("Post not found in this group");
        }

        // Kiểm tra quyền truy cập nếu nhóm là private
        if (group.getPrivacy() == Group.GroupPrivacy.PRIVATE) {
            boolean isMember = groupMemberRepository.findByGroupAndUser(group,
                    usersRepository.getReferenceById(currentUserId)).isPresent();

            if (!isMember) {
                throw new AccessDeniedException("You don't have permission to view posts in this group");
            }
        }

        return GroupPostDTO.fromEntity(post, currentUserId);
    }

    @Transactional(readOnly = true)
    public Page<GroupPostDTO> getPostsFromJoinedGroups(Long currentUserId, Pageable pageable) {
        Page<Posts> posts = postsRepository.findPostsFromJoinedGroups(currentUserId, pageable);
        return posts.map(post -> GroupPostDTO.fromEntity(post, currentUserId));
    }

    @Transactional(readOnly = true)
    public Page<GroupPostDTO> getPostsFromPublicGroups(Pageable pageable, Long currentUserId) {
        Page<Posts> posts = postsRepository.findPostsFromPublicGroups(pageable);
        return posts.map(post -> GroupPostDTO.fromEntity(post, currentUserId));
    }
}