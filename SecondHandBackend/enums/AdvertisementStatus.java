package com.ap.SecondHandBackend.enums;

public enum AdvertisementStatus {
    PENDING,     // در انتظار بررسی مدیر
    ACTIVE,      // تایید شده و قابل نمایش
    REJECTED,    // رد شده
    SOLD,        // فروخته شده
    DELETED      // حذف شده
}