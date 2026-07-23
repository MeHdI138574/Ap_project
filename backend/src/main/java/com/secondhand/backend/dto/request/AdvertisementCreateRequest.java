package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * ورودی ثبت آگهی جدید..
 */
public record AdvertisementCreateRequest(
        @NotBlank(message = "عنوان الزامی است") String title,
        @NotBlank(message = "توضیحات الزامی است") String description,
        @NotNull(message = "قیمت الزامی است") @Positive(message = "قیمت باید مثبت باشد") Double price,
        @NotNull(message = "دسته‌بندی الزامی است") Long categoryId,
        @NotNull(message = "شهر الزامی است") Long cityId,
) {
}
