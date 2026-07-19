package com.ap.SecondHandBackend.dto.request;

public class ImageRequest {

    private Long advertisementId;
    private String imageUrl;


    public ImageRequest() {
    }


    public ImageRequest(Long advertisementId, String imageUrl) {
        this.advertisementId = advertisementId;
        this.imageUrl = imageUrl;
    }


    public Long getAdvertisementId() {
        return advertisementId;
    }

    public void setAdvertisementId(Long advertisementId) {
        this.advertisementId = advertisementId;
    }


    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}