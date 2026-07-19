package com.ap.SecondHandBackend.service;

import com.ap.SecondHandBackend.dto.request.AdvertisementRequest;
import com.ap.SecondHandBackend.dto.response.AdvertisementResponse;

import java.util.List;

public interface AdvertisementService {

    AdvertisementResponse createAdvertisement(
            AdvertisementRequest request,
            Long userId
    );

    AdvertisementResponse getAdvertisementById(Long id);

    List<AdvertisementResponse> getAllAdvertisements();

    AdvertisementResponse updateAdvertisement(
            Long id,
            AdvertisementRequest request
    );

    void deleteAdvertisement(Long id);

    List<AdvertisementResponse> getMyAdvertisements(Long userId);
}