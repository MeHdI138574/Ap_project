package com.ap.SecondHandBackend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RatingResponse {

    private Long id;

    private Integer score;

    private String comment;

    private UserResponse buyer;

    private UserResponse seller;

    private AdvertisementResponse advertisement;

    private LocalDateTime createdAt;
}