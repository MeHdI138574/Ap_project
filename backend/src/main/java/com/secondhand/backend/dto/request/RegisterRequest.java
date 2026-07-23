package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * ورودی درخواست ثبت‌نام کاربر جدید.
 */
public record RegisterRequest(
        @NotBlank(message = "نام و نام خانوادگی الزامی است") String fullName,
        @NotBlank(message = "نام کاربری الزامی است") String username,
        @NotBlank(message = "رمز عبور الزامی است") String password,
        @NotBlank(message = "شماره تماس الزامی است") String phoneNumber,
        String email
) {
}
