package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Reacts.CheckLikeStatusRequest;
import com.example.Web_Social.DTO.Reacts.DeleteReactRequestDTO;
import com.example.Web_Social.DTO.Reacts.ReactRequestDTO;
import com.example.Web_Social.Entity.Reacts;
import com.example.Web_Social.Service.ReactService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reacts")
public class ReactsController {

    @Autowired
    private ReactService reactsService;

    @PostMapping("/create")
    public ResponseEntity<Void> createReact(
            @RequestBody ReactRequestDTO reactReqDTO,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Reacts newReact = reactsService.createReact(reactReqDTO, currentUser.getUser().getUserID());
       return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteReact(
            @RequestBody DeleteReactRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        try {
            reactsService.deleteReact(request, currentUser.getUser().getUserID());
            return ResponseEntity.ok().body("React deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/like-status")
    public ResponseEntity<?> checkLikeStatus(
            @RequestBody CheckLikeStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        try {
            boolean isLiked = reactsService.checkLikeStatus(request, currentUser.getUser().getUserID());
            return ResponseEntity.ok(Collections.singletonMap("isLiked", isLiked));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
