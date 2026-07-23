package com.ap.SecondHandBackend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResponse {

    private Long id;

    private String content;

    private UserResponse sender;

    private LocalDateTime sentAt;
}