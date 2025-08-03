package com.example.Web_Social.Service;

import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Comments;
import com.example.Web_Social.Repository.MediaRepository;
import com.example.Web_Social.Repository.PostRepository;
//import com.example.Web_Social.Repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

@Service
public class MediaService {

    @Autowired
    private MediaRepository mediaRepository;

    @Autowired
    private PostRepository postRepository;
//
//    @Autowired
//    private CommentRepository commentRepository;

    // Create a new media
    public Media saveMedia(Media media) {
        return mediaRepository.save(media);
    }

    // Get media by ID
    public Optional<Media> getMediaById(Long mediaId) {
        return mediaRepository.findByMediaID(mediaId);
    }

    // Get all media
    public List<Media> getAllMedia() {
        return mediaRepository.findAll();
    }

    // Get media by post ID
    public List<Media> getMediaByPost(Long postId) {
        return mediaRepository.findByPost_PostID(postId);
    }

    // Get media by comment ID
    public List<Media> getMediaByComment(Long commentId) {
        return mediaRepository.findByComment_commentID(commentId);
    }

    // Update media
    public Media updateMedia(Long mediaId, Media mediaDetails) {
        Media media = mediaRepository.findByMediaID(mediaId)
                .orElseThrow(() -> new RuntimeException("Media not found with id: " + mediaId));

        // Check if the authenticated user is the owner of the post or comment
        // This would require additional logic depending on your application structure

        media.setUrl(mediaDetails.getUrl());
        media.setType(mediaDetails.getType());

        return mediaRepository.save(media);
    }

    // Delete media
    public void deleteMedia(Long mediaId) {
        Media media = mediaRepository.findByMediaID(mediaId)
                .orElseThrow(() -> new RuntimeException("Media not found with id: " + mediaId));

        // Check if the authenticated user is the owner of the post or comment
        // This would require additional logic depending on your application structure

        mediaRepository.delete(media);
    }

    // Add media to a post
    public Media addMediaToPost(Long postId, Media media) {
        Posts post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));

        media.setPost(post);
        return mediaRepository.save(media);
    }

    // Add media to a comment
//    public Media addMediaToComment(Long commentId, Media media) {
//        Comments comment = commentRepository.findById(commentId)
//                .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));
//
//        media.setComment(comment);
//        return mediaRepository.save(media);
//    }
}