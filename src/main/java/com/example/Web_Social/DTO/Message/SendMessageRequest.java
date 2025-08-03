package com.example.Web_Social.DTO.Message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    private String content;
    private Long conversationId;
    private List<AttachmentDTO> attachments;
}
