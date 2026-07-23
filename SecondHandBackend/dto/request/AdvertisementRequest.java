package com.ap.SecondHandBackend.dto.request;

public class AdvertisementRequest {

    private String title;
    private String description;
    private double price;

    private Long userId;
    private Long categoryId;
    private Long cityId;

    public AdvertisementRequest() {
    }

    public AdvertisementRequest(String title, String description, double price,
                                Long userId, Long categoryId, Long cityId) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.userId = userId;
        this.categoryId = categoryId;
        this.cityId = cityId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getCityId() {
        return cityId;
    }

    public void setCityId(Long cityId) {
        this.cityId = cityId;
    }
}