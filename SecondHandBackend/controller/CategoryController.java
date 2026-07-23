package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.entity.Category;
import com.ap.SecondHandBackend.repository.CategoryRepository;


import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {


    private final CategoryRepository categoryRepository;



    @GetMapping
    public List<Category> getAll(){

        return categoryRepository.findAll();

    }



    @PostMapping
    public Category create(
            @RequestBody Category category
    ){

        return categoryRepository.save(category);

    }

}