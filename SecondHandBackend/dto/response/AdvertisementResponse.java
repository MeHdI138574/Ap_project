package com.ap.SecondHandBackend.dto.response;

import com.ap.SecondHandBackend.enums.AdvertisementStatus;
import lombok.Data;

import java.util.List;

@Data
public class AdvertisementResponse {

    private Long id;

    private String title;

    private String description;

    private Double price;

    private AdvertisementStatus status;

    private UserResponse seller;

    private CategoryResponse category;

    private CityResponse city;

    private List<ImageResponse> images;

}