package com.secondhand.backend.service;

import com.secondhand.backend.dto.request.CategoryRequest;
import com.secondhand.backend.dto.response.CategoryResponse;
import com.secondhand.backend.entity.Category;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> listAll() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();
    }

    public CategoryResponse create(CategoryRequest req) {
        if (categoryRepository.existsByName(req.name())) {
            throw new ApiException("این دسته‌بندی قبلاً وجود دارد", HttpStatus.BAD_REQUEST);
        }
        Category saved = categoryRepository.save(new Category(req.name()));
        return new CategoryResponse(saved.getId(), saved.getName());
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ApiException("دسته‌بندی یافت نشد", HttpStatus.NOT_FOUND);
        }
        categoryRepository.deleteById(id);
    }

    public Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException("دسته‌بندی یافت نشد", HttpStatus.NOT_FOUND));
    }
}
