package com.secondhand.frontend.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * تمام DTOهای درخواست/پاسخ سمت کلاینت در یک فایل نگه‌داری می‌شوند تا ساختار پروژه
 * ساده بماند. هر رکورد دقیقاً معادل DTO مشابه در سمت Backend است، بنابراین Jackson
 * می‌تواند بدون تنظیمات اضافه، JSON دریافتی از سرور را مستقیماً در این کلاس‌ها serialize/
 * deserialize کند.
 */
public final class Models {

    private Models() {
    }

    // ---------------------- Requestها ----------------------

    public record LoginRequest(String username, String password) {
    }

    public record RegisterRequest(String fullName, String username, String password, String phoneNumber, String email) {
    }

    public record AdvertisementCreateRequest(String title, String description, Double price,
                                               Long categoryId, Long cityId, List<String> imagePaths) {
    }

    public record AdvertisementUpdateRequest(String title, String description, Double price,
                                               Long categoryId, Long cityId) {
    }

    public record MessageRequest(String content) {
    }

    public record StartConversationRequest(Long advertisementId, String message) {
    }

    public record RatingRequest(Integer score, String comment) {
    }

    public record RejectRequest(String reason) {
    }

    // ---------------------- Responseها ----------------------

    public record LoginResponse(String token, Long userId, String username, String fullName, String role) {
    }

    public record UserResponse(Long id, String username, String fullName, String phoneNumber, String email,
                                String role, String status, double averageRating, long ratingCount) {
    }

    public record CategoryResponse(Long id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }

    public record CityResponse(Long id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }

    public record AdvertisementResponse(Long id, String title, String description, double price, String status,
                                         String rejectionReason, CategoryResponse category, CityResponse city,
                                         UserResponse owner, List<String> images, LocalDateTime createdAt) {
    }

    public record AdvertisementSummaryResponse(Long id, String title, double price, String categoryName,
                                                 String cityName, String status, String thumbnail,
                                                 LocalDateTime createdAt) {
    }

    public record ConversationResponse(Long id, Long advertisementId, String advertisementTitle, Long otherUserId,
                                        String otherUsername, String lastMessage, LocalDateTime lastMessageAt) {
    }

    public record MessageResponse(Long id, Long conversationId, Long senderId, String senderUsername,
                                   String content, LocalDateTime sentAt) {
    }

    public record RatingResponse(Long id, int score, String comment, String raterUsername, LocalDateTime createdAt) {
    }
}
