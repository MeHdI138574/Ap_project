package com.ap.SecondHandBackend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminReviewResponse {

    private Long id;

    private AdvertisementResponse advertisement;

    private UserResponse admin;

    private String decision;

    private String description;

    private LocalDateTime reviewedAt;
}