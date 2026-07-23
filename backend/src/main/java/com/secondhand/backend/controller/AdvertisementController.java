package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.AdvertisementCreateRequest;
import com.secondhand.backend.dto.request.AdvertisementUpdateRequest;
import com.secondhand.backend.dto.response.AdvertisementResponse;
import com.secondhand.backend.dto.response.AdvertisementSummaryResponse;
import com.secondhand.backend.entity.Advertisement;
import com.secondhand.backend.security.CurrentUserProvider;
import com.secondhand.backend.service.AdvertisementService;
import com.secondhand.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * این کنترلر قلب تپش قابلیت‌های مربوط به آگهی را ارائه می‌دهد:
 * ثبت، ویرایش، حذف، فروخته‌شده اعلام کردن، جست‌وجو/فیلتر و مشاهده آگهی‌های خود.
 */
@RestController
@RequestMapping("/api/ads")
public class AdvertisementController {

    private final AdvertisementService advertisementService;
    private final AuthService authService;
    private final CurrentUserProvider currentUserProvider;

    public AdvertisementController(AdvertisementService advertisementService, AuthService authService,
                                    CurrentUserProvider currentUserProvider) {
        this.advertisementService = advertisementService;
        this.authService = authService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public List<AdvertisementSummaryResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sort) {
        return advertisementService.search(keyword, categoryId, cityId, minPrice, maxPrice, sort);
    }

    @GetMapping("/my")
    public List<AdvertisementSummaryResponse> myAds() {
        return advertisementService.myAds(currentUserProvider.getCurrentUser());
    }

    @GetMapping("/{id}")
    public AdvertisementResponse getOne(@PathVariable Long id) {
        Advertisement ad = advertisementService.getEntity(id);
        AdvertisementResponse response = advertisementService.toResponse(ad);
        // owner را با اطلاعات کامل (شامل میانگین امتیاز) تکمیل می‌کنیم
        return withOwner(response, ad);
    }

    @PostMapping
    public AdvertisementResponse create(@Valid @RequestBody AdvertisementCreateRequest req) {
        var response = advertisementService.create(currentUserProvider.getCurrentUser(), req);
        return withOwner(response, advertisementService.getEntity(response.id()));
    }

    @PutMapping("/{id}")
    public AdvertisementResponse update(@PathVariable Long id, @Valid @RequestBody AdvertisementUpdateRequest req) {
        var response = advertisementService.update(currentUserProvider.getCurrentUser(), id, req);
        return withOwner(response, advertisementService.getEntity(id));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        advertisementService.delete(currentUserProvider.getCurrentUser(), id);
    }

    @PutMapping("/{id}/sold")
    public AdvertisementResponse markSold(@PathVariable Long id) {
        var response = advertisementService.markAsSold(currentUserProvider.getCurrentUser(), id);
        return withOwner(response, advertisementService.getEntity(id));
    }

    private AdvertisementResponse withOwner(AdvertisementResponse response, Advertisement ad) {
        return new AdvertisementResponse(
                response.id(), response.title(), response.description(), response.price(),
                response.status(), response.rejectionReason(), response.category(), response.city(),
                authService.toUserResponse(ad.getOwner()), response.images(), response.createdAt()
        );
    }
}
