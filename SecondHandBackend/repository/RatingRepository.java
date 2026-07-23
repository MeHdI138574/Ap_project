package com.ap.SecondHandBackend.repository;

import com.ap.SecondHandBackend.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findBySellerId(Long sellerId);

    boolean existsByBuyerIdAndAdvertisementId(
            Long buyerId,
            Long advertisementId
    );
}