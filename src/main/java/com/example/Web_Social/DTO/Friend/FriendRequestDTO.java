package com.example.Web_Social.DTO.Friend;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FriendRequestDTO {
    private Long receiverId;
    private String status; // For update requests
}