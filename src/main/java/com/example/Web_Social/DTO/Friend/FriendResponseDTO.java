package com.example.Web_Social.DTO.Friend;

import com.example.Web_Social.DTO.Users.UserDTO;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Data
public class FriendResponseDTO {
    private Long id;
    private UserDTO sender;
    private UserDTO receiver;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}