package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Friend.FriendRequestDTO;
import com.example.Web_Social.DTO.Friend.FriendResponseDTO;
import com.example.Web_Social.DTO.Friend.FriendshipStatusDTO;
import com.example.Web_Social.DTO.Users.UserDTO;
import com.example.Web_Social.Entity.Friendship;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.CustomException;
import com.example.Web_Social.Repository.FriendshipRepository;
import com.example.Web_Social.Repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FriendshipService {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private UsersRepository userRepository;

    @Autowired
    private NotificationService notificationService; // Thêm NotificationService


    public FriendshipStatusDTO checkFriendshipStatus(Long currentUserId, Long otherUserId) {
        FriendshipStatusDTO response = new FriendshipStatusDTO();

        if (currentUserId.equals(otherUserId)) {
            response.setStatus("SELF");
            return response;
        }

        Users currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Current user not found"));

        Users otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Other user not found"));

        Optional<Friendship> friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, otherUser);

        if (friendship.isEmpty()) {
            response.setStatus("NOT_FRIENDS");
            return response;
        }

        Friendship fs = friendship.get();
        response.setRequestId(fs.getFriendshipID());

        switch (fs.getStatus()) {
            case ACCEPTED:
                response.setStatus("FRIENDS");
                break;
            case PENDING:
                response.setStatus(fs.getSender().getUserID().equals(currentUserId) ? "REQUEST_SENT" : "REQUEST_RECEIVED");
                break;
            case DECLINED:
                response.setStatus("DECLINED");
                break;
            default:
                response.setStatus("UNKNOWN");
        }

        return response;
    }

    @Transactional
    public FriendResponseDTO sendFriendRequest(Long senderId, FriendRequestDTO dto) {
        Users sender = userRepository.findById(senderId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));

        Users receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Receiver not found"));

        if (senderId.equals(dto.getReceiverId())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Cannot send request to yourself");
        }

        Optional<Friendship> existingFriendshipOpt = friendshipRepository.findFriendshipBetweenUsers(sender, receiver);

        if (existingFriendshipOpt.isPresent()) {
            Friendship existingFriendship = existingFriendshipOpt.get();

            // Kiểm tra xem sender hiện tại có phải là người gửi trong existingFriendship không
            if (existingFriendship.getSender().getUserID().equals(sender.getUserID())) {
                switch (existingFriendship.getStatus()) {
                    case DECLINED:
                        existingFriendship.setStatus(Friendship.FriendshipStatus.PENDING);
                        existingFriendship = friendshipRepository.save(existingFriendship);
                        notificationService.createFriendRequestNotification(receiver, sender);
                        return convertToDTO(existingFriendship);
                    case PENDING:
                        throw new CustomException(HttpStatus.CONFLICT, "Friend request already pending");
                    case ACCEPTED:
                        throw new CustomException(HttpStatus.CONFLICT, "Already friends");
                    default:
                        throw new CustomException(HttpStatus.CONFLICT, "Invalid friendship status");
                }
            } else {
                // Trường hợp existingFriendship có sender là receiver hiện tại
                switch (existingFriendship.getStatus()) {
                    case DECLINED:
                        // Xóa existing và tạo mới với chiều ngược lại
                        friendshipRepository.delete(existingFriendship);
                        Friendship newFriendship = new Friendship();
                        newFriendship.setSender(sender);
                        newFriendship.setReceiver(receiver);
                        newFriendship.setStatus(Friendship.FriendshipStatus.PENDING);
                        newFriendship = friendshipRepository.save(newFriendship);
                        notificationService.createFriendRequestNotification(receiver, sender);
                        return convertToDTO(newFriendship);
                    case PENDING:
                        throw new CustomException(HttpStatus.CONFLICT, "There is a pending request from the other user");
                    case ACCEPTED:
                        throw new CustomException(HttpStatus.CONFLICT, "Already friends");
                    default:
                        throw new CustomException(HttpStatus.CONFLICT, "Invalid friendship status");
                }
            }
        } else {
            // Tạo mới friendship
            Friendship newFriendship = new Friendship();
            newFriendship.setSender(sender);
            newFriendship.setReceiver(receiver);
            newFriendship.setStatus(Friendship.FriendshipStatus.PENDING);
            newFriendship = friendshipRepository.save(newFriendship);
            notificationService.createFriendRequestNotification(receiver, sender);
            return convertToDTO(newFriendship);
        }
    }

    @Transactional
    public FriendResponseDTO updateFriendRequest(Long requestId, Long userId, FriendRequestDTO dto) {
        try {

            Friendship friendship = friendshipRepository.findById(requestId)
                    .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Request not found"));


            if (!friendship.getReceiver().getUserID().equals(userId)) {
                throw new CustomException(HttpStatus.FORBIDDEN, "Not allowed to update this request");
            }

            try {
                String status = dto.getStatus().toUpperCase();
                Friendship.FriendshipStatus newStatus = Friendship.FriendshipStatus.valueOf(status);


                if (!List.of("ACCEPTED", "DECLINED").contains(newStatus.name())) {
                    throw new IllegalArgumentException();
                }

                friendship.setStatus(newStatus);
                friendship = friendshipRepository.save(friendship);

                // Gọi thông báo phản hồi
                Users senderOfRequest = friendship.getSender(); // Người gửi lời mời ban đầu
                Users receiverOfRequest = friendship.getReceiver(); // Người vừa phản hồi

                if (newStatus == Friendship.FriendshipStatus.ACCEPTED) {
                    notificationService.createFriendResponseNotification(
                            senderOfRequest, // Gửi thông báo đến người gửi lời mời
                            receiverOfRequest, // Người phản hồi (đã chấp nhận)
                            true // isAccepted = true
                    );
                } else if (newStatus == Friendship.FriendshipStatus.DECLINED) {
                    notificationService.createFriendResponseNotification(
                            senderOfRequest, // Gửi thông báo đến người gửi lời mời
                            receiverOfRequest, // Người phản hồi (đã từ chối)
                            false // isAccepted = false
                    );
                }

                return convertToDTO(friendship);
            } catch (IllegalArgumentException e) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "Invalid status");
            }
        } catch (IllegalArgumentException e) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
    }

    public List<FriendResponseDTO> getFriendRequests(Long userId, String type) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));

        List<Friendship> requests;
        if("sent".equalsIgnoreCase(type)) {
            requests = friendshipRepository.findBySenderAndStatus(user, Friendship.FriendshipStatus.PENDING);
        } else if("received".equalsIgnoreCase(type)) {
            requests = friendshipRepository.findByReceiverAndStatus(user, Friendship.FriendshipStatus.PENDING);
        } else {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Invalid request type");
        }

        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FriendResponseDTO> getFriends(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));

        List<Friendship> friendships = friendshipRepository.findBySenderOrReceiverAndStatus(
                user, user, Friendship.FriendshipStatus.ACCEPTED
        );

        return friendships.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteFriendship(Long requestId, Long userId) {
        Friendship friendship = friendshipRepository.findById(requestId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Request not found"));

        if(!friendship.getSender().getUserID().equals(userId) &&
                !friendship.getReceiver().getUserID().equals(userId)) {
            throw new CustomException(HttpStatus.FORBIDDEN, "Not authorized to delete");
        }

        friendshipRepository.delete(friendship);
    }

    private FriendResponseDTO convertToDTO(Friendship friendship) {
        FriendResponseDTO dto = new FriendResponseDTO();
        dto.setId(friendship.getFriendshipID());
        dto.setSender(convertUserToDTO(friendship.getSender())); // Sử dụng UserDTO thay vì Users entity
        dto.setReceiver(convertUserToDTO(friendship.getReceiver()));
        dto.setStatus(friendship.getStatus().name());
        dto.setCreatedAt(friendship.getCreatedAt());
        dto.setUpdatedAt(friendship.getUpdatedAt());
        return dto;
    }

    private UserDTO convertUserToDTO(Users user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setUserId(user.getUserID());
        userDTO.setFirstName(user.getUserFirstName());
        userDTO.setLastName(user.getUserLastName());
        userDTO.setAvatar(user.getUserImageAvatar());
        return userDTO;
    }
}