package com.secondhand.backend.entity;

/**
 * وضعیت حساب کاربری.
 * ACTIVE  = کاربر فعال و مجاز به استفاده از سامانه
 * BLOCKED = کاربر مسدود شده توسط مدیر (نمی‌تواند وارد شود یا پیام بدهد)
 */
public enum UserStatus {
    ACTIVE,
    BLOCKED
}
