package com.ap.SecondHandBackend.dto.request;

public class ConversationRequest {

    private Long buyerId;
    private Long sellerId;
    private Long advertisementId;

    public ConversationRequest() {
    }

    public ConversationRequest(Long buyerId, Long sellerId, Long advertisementId) {
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.advertisementId = advertisementId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public Long getAdvertisementId() {
        return advertisementId;
    }

    public void setAdvertisementId(Long advertisementId) {
        this.advertisementId = advertisementId;
    }
}