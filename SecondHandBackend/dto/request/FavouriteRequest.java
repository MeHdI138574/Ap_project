package com.ap.SecondHandBackend.dto.request;

public class FavoriteRequest {

    private Long userId;
    private Long advertisementId;

    public FavoriteRequest() {
    }

    public FavoriteRequest(Long userId, Long advertisementId) {
        this.userId = userId;
        this.advertisementId = advertisementId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAdvertisementId() {
        return advertisementId;
    }

    public void setAdvertisementId(Long advertisementId) {
        this.advertisementId = advertisementId;
    }
}