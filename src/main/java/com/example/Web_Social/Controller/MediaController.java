package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Media.MediaRequest;
import com.example.Web_Social.DTO.Media.MediaResponse;
import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    @Autowired
    private MediaService mediaService;
//
//    // Convert Media to MediaResponse
//    private MediaResponse convertToResponse(Media media) {
//        MediaResponse response = new MediaResponse();
//        response.setMediaId(media.getMediaID());
//        response.setUrl(media.getUrl());
//        response.setType(media.getType());
//
//        if (media.getPost() != null) {
//            response.setPostId(media.getPost().getPostID());
//        }
////
////        if (media.getComment() != null) {
////            response.setCommentId(media.getComment().getcommentID());
////        }
//
//        return response;
//    }
//
//    // Get all media
//    @GetMapping
//    public ResponseEntity<List<MediaResponse>> getAllMedia() {
//        List<MediaResponse> mediaList = mediaService.getAllMedia()
//                .stream()
//                .map(this::convertToResponse)
//                .collect(Collectors.toList());
//        return ResponseEntity.ok(mediaList);
//    }
//
//    // Get media by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<MediaResponse> getMediaById(@PathVariable Long id) {
//        return mediaService.getMediaById(id)
//                .map(media -> ResponseEntity.ok(convertToResponse(media)))
//                .orElse(ResponseEntity.notFound().build());
//    }
//
//    // Get media by post ID
//    @GetMapping("/post/{postId}")
//    public ResponseEntity<List<MediaResponse>> getMediaByPost(@PathVariable Long postId) {
//        List<MediaResponse> mediaList = mediaService.getMediaByPost(postId)
//                .stream()
//                .map(this::convertToResponse)
//                .collect(Collectors.toList());
//        return ResponseEntity.ok(mediaList);
//    }
//
//    // Get media by comment ID
//    @GetMapping("/comment/{commentId}")
//    public ResponseEntity<List<MediaResponse>> getMediaByComment(@PathVariable Long commentId) {
//        List<MediaResponse> mediaList = mediaService.getMediaByComment(commentId)
//                .stream()
//                .map(this::convertToResponse)
//                .collect(Collectors.toList());
//        return ResponseEntity.ok(mediaList);
//    }
//
//    // Create new media
//    @PostMapping
//    public ResponseEntity<MediaResponse> createMedia(@RequestBody MediaRequest mediaRequest) {
//        Media media = new Media();
//        media.setUrl(mediaRequest.getUrl());
//        media.setType(mediaRequest.getType());
//
//        Media savedMedia;
//        if (mediaRequest.getPostId() != null) {
//            savedMedia = mediaService.addMediaToPost(mediaRequest.getPostId(), media);
////        } else if (mediaRequest.getCommentId() != null) {
////            savedMedia = mediaService.addMediaToComment(mediaRequest.getCommentId(), media);
//        } else {
//            savedMedia = mediaService.saveMedia(media);
//        }
//
//        return new ResponseEntity<>(convertToResponse(savedMedia), HttpStatus.CREATED);
//    }
//
//    // Update media
//    @PutMapping("/{id}")
//    public ResponseEntity<MediaResponse> updateMedia(@PathVariable Long id, @RequestBody MediaRequest mediaRequest) {
//        try {
//            Media media = new Media();
//            media.setUrl(mediaRequest.getUrl());
//            media.setType(mediaRequest.getType());
//
//            Media updatedMedia = mediaService.updateMedia(id, media);
//            return ResponseEntity.ok(convertToResponse(updatedMedia));
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
//        }
//    }
//
//    // Delete media
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteMedia(@PathVariable Long id) {
//        try {
//            mediaService.deleteMedia(id);
//            return ResponseEntity.noContent().build();
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
//        }
//    }
//
//    // Add media to post
//    @PostMapping("/post/{postId}")
//    public ResponseEntity<MediaResponse> addMediaToPost(@PathVariable Long postId, @RequestBody MediaRequest mediaRequest) {
//        Media media = new Media();
//        media.setUrl(mediaRequest.getUrl());
//        media.setType(mediaRequest.getType());
//
//        Media savedMedia = mediaService.addMediaToPost(postId, media);
//        return new ResponseEntity<>(convertToResponse(savedMedia), HttpStatus.CREATED);
//    }

    // Add media to comment
//    @PostMapping("/comment/{commentId}")
//    public ResponseEntity<MediaResponse> addMediaToComment(@PathVariable Long commentId, @RequestBody MediaRequest mediaRequest) {
//        Media media = new Media();
//        media.setUrl(mediaRequest.getUrl());
//        media.setType(mediaRequest.getType());
//
//        Media savedMedia = mediaService.addMediaToComment(commentId, media);
//        return new ResponseEntity<>(convertToResponse(savedMedia), HttpStatus.CREATED);
//    }
}