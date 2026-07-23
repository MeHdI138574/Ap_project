package com.secondhand.backend.entity;

import jakarta.persistence.*;

/**
 * دسته‌بندی آگهی‌ها (مثل: موبایل، لوازم خانه، وسیله نقلیه و ...).
 * در این نسخه ساختار ساده (بدون زیردسته) استفاده شده است.
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    public Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
