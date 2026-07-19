package com.ap.SecondHandBackend.dto.request;

public class AdminReviewRequest {

    private Long advertisementId;
    private String status;
    private String description;


    public AdminReviewRequest() {
    }


    public AdminReviewRequest(Long advertisementId, String status, String description) {
        this.advertisementId = advertisementId;
        this.status = status;
        this.description = description;
    }


    public Long getAdvertisementId() {
        return advertisementId;
    }

    public void setAdvertisementId(Long advertisementId) {
        this.advertisementId = advertisementId;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}