package com.ap.SecondHandBackend.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class ConversationResponse {

    private Long id;

    private AdvertisementResponse advertisement;

    private UserResponse buyer;

    private UserResponse seller;

    private List<MessageResponse> messages;
}