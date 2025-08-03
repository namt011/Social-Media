package com.example.Web_Social.DTO.Message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAvatar;
    private boolean isAdmin;
}