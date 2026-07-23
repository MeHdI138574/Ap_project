package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.CategoryRequest;
import com.secondhand.backend.dto.response.CategoryResponse;
import com.secondhand.backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/api/categories")
    public List<CategoryResponse> listAll() {
        return categoryService.listAll();
    }

    // مدیریت دسته‌بندی‌ها فقط توسط مدیر (SecurityConfig: /api/admin/**) قابل انجام است
    @PostMapping("/api/admin/categories")
    public CategoryResponse create(@Valid @RequestBody CategoryRequest req) {
        return categoryService.create(req);
    }

    @DeleteMapping("/api/admin/categories/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}
