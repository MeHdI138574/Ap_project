package com.secondhand.backend.dto.response;

import java.time.LocalDateTime;

/**
 * پاسخ خلاصه‌شده برای لیست آگهی‌ها (سریع‌تر از پاسخ کامل).
 */
public record AdvertisementSummaryResponse(
        Long id,
        String title,
        double price,
        String categoryName,
        String cityName,
        String status,
        String thumbnail,
        LocalDateTime createdAt
) {
}
