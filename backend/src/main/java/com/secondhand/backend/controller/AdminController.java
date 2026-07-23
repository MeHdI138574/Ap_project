package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.RejectRequest;
import com.secondhand.backend.dto.response.AdvertisementSummaryResponse;
import com.secondhand.backend.dto.response.UserResponse;
import com.secondhand.backend.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * قابلیت‌های اختصاصی مدیر سیستم: بررسی (تایید/رد/حذف) آگهی‌ها و مدیریت کاربران
 * (مسدودسازی/فعال‌سازی مجدد). همه مسیرهای این کنترلر زیر /api/admin هستند و طبق
 * SecurityConfig فقط برای نقش ADMIN مجاز می‌باشند.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/ads/pending")
    public List<AdvertisementSummaryResponse> pendingAds() {
        return adminService.pendingAds();
    }

    @PutMapping("/ads/{id}/approve")
    public void approve(@PathVariable Long id) {
        adminService.approveAd(id);
    }

    @PutMapping("/ads/{id}/reject")
    public void reject(@PathVariable Long id, @Valid @RequestBody RejectRequest req) {
        adminService.rejectAd(id, req.reason());
    }

    @DeleteMapping("/ads/{id}")
    public void deleteAd(@PathVariable Long id) {
        adminService.deleteAnyAd(id);
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.listUsers();
    }

    @PutMapping("/users/{id}/block")
    public void block(@PathVariable Long id) {
        adminService.blockUser(id);
    }

    @PutMapping("/users/{id}/unblock")
    public void unblock(@PathVariable Long id) {
        adminService.unblockUser(id);
    }
}
