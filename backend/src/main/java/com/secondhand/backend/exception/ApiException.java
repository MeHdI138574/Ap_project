package com.secondhand.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * خطای اختصاصی خودمان که هر جا در منطق اصلی برنامه یک خطای منطقی (مانند عدم دسترسی،
 * داده تکراری، عدم دسترسی مجاز) پیش بیاید، این خطا را پرتاب می‌کنیم. گیرنده‌ی
 * GlobalExceptionHandler آن را به یک پاسخ HTTP مناسب تبدیل می‌کند.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
