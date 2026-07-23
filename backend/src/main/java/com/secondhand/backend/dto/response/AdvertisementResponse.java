package com.secondhand.backend.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * پاسخ کامل جزئیات یک آگهی برای صفحه‌ی جزئیات.
 */
public record AdvertisementResponse(
        Long id,
        String title,
        String description,
        double price,
        String status,
        String rejectionReason,
        CategoryResponse category,
        CityResponse city,
        UserResponse owner,
        LocalDateTime createdAt
) {
}
