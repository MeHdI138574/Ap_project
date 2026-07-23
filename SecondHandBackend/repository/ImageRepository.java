package com.ap.SecondHandBackend.repository;

import com.ap.SecondHandBackend.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImageRepository extends JpaRepository<Image, Long> {

    List<Image> findByAdvertisementId(Long advertisementId);
}