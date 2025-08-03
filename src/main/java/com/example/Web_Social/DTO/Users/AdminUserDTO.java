package com.example.Web_Social.DTO.Users;


import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdminUserDTO {
    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDateTime createdAt;
    private Boolean isBanned;
    private LocalDateTime suspendedUntil;
    private String role;
    private Long reportCount;
    private String userImageAvatar;
}
