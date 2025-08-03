package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.ApiResponse;
import com.example.Web_Social.DTO.Friend.FriendRequestDTO;
import com.example.Web_Social.DTO.Friend.FriendResponseDTO;
import com.example.Web_Social.DTO.Friend.FriendshipStatusDTO;
import com.example.Web_Social.Exceptions.AccessDeniedException;
import com.example.Web_Social.Exceptions.InvalidActionException;
import com.example.Web_Social.Exceptions.InvalidRequestTypeException;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Service.FriendshipService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import com.sun.jdi.request.DuplicateRequestException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendshipService friendshipService;

    @PostMapping("/request")
    public ResponseEntity<ApiResponse<FriendResponseDTO>> sendFriendRequest(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid FriendRequestDTO dto) {

        final String methodName = "sendFriendRequest";
        log.info("[{}] User {} sending friend request to {}",
                methodName, userDetails.getUser().getUserID(), dto.getReceiverId());

        try {
            FriendResponseDTO response = friendshipService.sendFriendRequest(
                    userDetails.getUser().getUserID(),
                    dto
            );

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Friend request sent", response)
            );

        } catch (ResourceNotFoundException ex) {
            log.error("[{}] User not found: {}", methodName, ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponse<>(false, ex.getMessage())
            );

        } catch (DuplicateRequestException ex) {
            log.warn("[{}] Duplicate request: {}", methodName, ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new ApiResponse<>(false, ex.getMessage())
            );

        } catch (Exception ex) {
            log.error("[{}] Unexpected error: {}", methodName, ex.getMessage());
            return ResponseEntity.internalServerError().body(
                    new ApiResponse<>(false, "Failed to send friend request")
            );
        }
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<ApiResponse<FriendshipStatusDTO>> checkFriendshipStatus(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long userId) {

        final String methodName = "checkFriendshipStatus";
        try {
            FriendshipStatusDTO status = friendshipService.checkFriendshipStatus(
                    userDetails.getUser().getUserID(),
                    userId
            );

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Friendship status retrieved", status)
            );

        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponse<>(false, ex.getMessage())
            );

        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse<>(false, "Failed to check friendship status")
            );
        }
    }

    @PutMapping("/requests/{requestId}")
    public ResponseEntity<ApiResponse<FriendResponseDTO>> respondToRequest(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long requestId,
            @RequestBody @Valid FriendRequestDTO dto) {

        final String methodName = "respondToRequest";
        log.info("[{}] User {} responding to request {}",
                methodName, userDetails.getUser().getUserID(), requestId);

        try {
            FriendResponseDTO response = friendshipService.updateFriendRequest(
                    requestId,
                    userDetails.getUser().getUserID(),
                    dto
            );

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Request updated", response)
            );

        } catch (ResourceNotFoundException ex) {
            log.error("[{}] Request not found: {}", methodName, requestId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponse<>(false, "Friend request not found")
            );

        } catch (InvalidActionException ex) {
            log.error("[{}] Invalid action: {}", methodName, ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ApiResponse<>(false, ex.getMessage())
            );

        } catch (AccessDeniedException ex) {
            log.error("[{}] Access denied: {}", methodName, ex.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ApiResponse<>(false, ex.getMessage())
            );
        }
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<FriendResponseDTO>>> getRequests(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam @NotBlank String type) {

        final String methodName = "getRequests";
        log.info("[{}] User {} fetching {} requests",
                methodName, userDetails.getUser().getUserID(), type);

        try {
            List<FriendResponseDTO> requests = friendshipService.getFriendRequests(
                    userDetails.getUser().getUserID(),
                    type
            );

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Requests retrieved", requests)
            );

        } catch (InvalidRequestTypeException ex) {
            log.error("[{}] Invalid request type: {}", methodName, type);
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Invalid request type")
            );
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FriendResponseDTO>>> getFriends(
            @RequestParam Long userId) {

        final String methodName = "getFriends";
        log.info("[{}] User {} fetching friends",
                methodName, userId);

        List<FriendResponseDTO> friends = friendshipService.getFriends(
                userId
        );

        if (friends.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "No friends found", Collections.emptyList())
            );
        }

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Friends list retrieved", friends)
        );
    }

    @DeleteMapping("/requests/{requestId}")
    public ResponseEntity<ApiResponse<Void>> deleteRequest(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long requestId) {

        final String methodName = "deleteRequest";
        log.info("[{}] User {} deleting request {}",
                methodName, userDetails.getUser().getUserID(), requestId);

        try {
            friendshipService.deleteFriendship(
                    requestId,
                    userDetails.getUser().getUserID()
            );

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Friendship deleted")
            );

        } catch (ResourceNotFoundException ex) {
            log.info("[{}] Request not found: {}", methodName, requestId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponse<>(false, "Friend request not found")
            );

        } catch (AccessDeniedException ex) {
            log.info("[{}] Access denied: {}", methodName, ex.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ApiResponse<>(false, ex.getMessage())
            );
        }
    }
}
