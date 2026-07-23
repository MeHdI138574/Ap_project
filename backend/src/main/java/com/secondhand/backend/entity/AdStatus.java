package com.secondhand.backend.entity;

/**
 * چرخه وضعیت یک آگهی.
 * PENDING  = ثبت شده و در انتظار بررسی مدیر (هنوز عمومی نیست)
 * ACTIVE   = تایید شده توسط مدیر و قابل مشاهده برای همه
 * REJECTED = توسط مدیر رد شده (همراه با دلیل رد)
 * DELETED  = توسط صاحب آگهی یا مدیر حذف شده (حذف نرم / soft delete)
 * SOLD     = توسط صاحب آگهی به عنوان فروخته‌شده علامت‌گذاری شده
 */
public enum AdStatus {
    PENDING,
    ACTIVE,
    REJECTED,
    DELETED,
    SOLD
}
