package com.ap.SecondHandBackend.dto.response;

import lombok.Data;

@Data
public class FavoriteResponse {

    private Long id;

    private UserResponse user;

    private AdvertisementResponse advertisement;
}