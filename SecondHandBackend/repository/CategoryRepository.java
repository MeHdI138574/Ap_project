package com.ap.SecondHandBackend.repository;


import com.ap.SecondHandBackend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CategoryRepository extends JpaRepository<Category, Long> {


}