package com.secondhand.backend.service;

import com.secondhand.backend.dto.response.AdvertisementSummaryResponse;
import com.secondhand.backend.dto.response.UserResponse;
import com.secondhand.backend.entity.AdStatus;
import com.secondhand.backend.entity.Advertisement;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.entity.UserStatus;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.AdvertisementRepository;
import com.secondhand.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * عملیات مخصوص مدیر سیستم: بررسی آگهی‌های در انتظار تایید و مدیریت کاربران.
 */
@Service
public class AdminService {

    private final AdvertisementRepository advertisementRepository;
    private final UserRepository userRepository;
    private final AdvertisementService advertisementService;
    private final AuthService authService;

    public AdminService(AdvertisementRepository advertisementRepository, UserRepository userRepository,
                         AdvertisementService advertisementService, AuthService authService) {
        this.advertisementRepository = advertisementRepository;
        this.userRepository = userRepository;
        this.advertisementService = advertisementService;
        this.authService = authService;
    }

    public List<AdvertisementSummaryResponse> pendingAds() {
        return advertisementService.pendingAds();
    }

    public void approveAd(Long adId) {
        Advertisement ad = advertisementService.getEntity(adId);
        ad.setStatus(AdStatus.ACTIVE);
        ad.setRejectionReason(null);
        advertisementRepository.save(ad);
    }

    public void rejectAd(Long adId, String reason) {
        Advertisement ad = advertisementService.getEntity(adId);
        ad.setStatus(AdStatus.REJECTED);
        ad.setRejectionReason(reason);
        advertisementRepository.save(ad);
    }

    public void deleteAnyAd(Long adId) {
        Advertisement ad = advertisementService.getEntity(adId);
        ad.setStatus(AdStatus.DELETED);
        advertisementRepository.save(ad);
    }

    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(authService::toUserResponse)
                .toList();
    }

    public void blockUser(Long userId) {
        User user = getUser(userId);
        user.setStatus(UserStatus.BLOCKED);
        userRepository.save(user);
    }

    public void unblockUser(Long userId) {
        User user = getUser(userId);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("کاربر یافت نشد", HttpStatus.NOT_FOUND));
    }
}
