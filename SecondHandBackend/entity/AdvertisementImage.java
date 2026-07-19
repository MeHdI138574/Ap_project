package com.ap.SecondHandBackend.entity;

import jakarta.persistence.*;

@Entity
public class AdvertisementImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String imageUrl;


    @ManyToOne
    @JoinColumn(name = "advertisement_id")
    private Advertisement advertisement;


    public Long getId() {
        return id;
    }


    public String getImageUrl() {
        return imageUrl;
    }


    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    public Advertisement getAdvertisement() {
        return advertisement;
    }


    public void setAdvertisement(Advertisement advertisement) {
        this.advertisement = advertisement;
    }
}