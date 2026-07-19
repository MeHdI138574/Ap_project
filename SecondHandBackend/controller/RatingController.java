package com.ap.SecondHandBackend.controller;

import com.ap.SecondHandBackend.entity.Rating;
import com.ap.SecondHandBackend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;


    // ثبت امتیاز برای فروشنده
    @PostMapping
    public ResponseEntity<Rating> createRating(
            @Valid @RequestBody RatingRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {

        Rating rating = ratingService.rate(
                principal.getUser(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(rating);
    }



    // گرفتن امتیازهای یک فروشنده
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Rating>> getSellerRatings(
            @PathVariable Long sellerId
    ) {

        return ResponseEntity.ok(
                ratingService.getForSeller(sellerId)
        );
    }



    // میانگین امتیاز فروشنده
    @GetMapping("/seller/{sellerId}/average")
    public ResponseEntity<Double> getAverage(
            @PathVariable Long sellerId
    ) {

        Double average =
                ratingService.getAverageForSeller(sellerId);

        return ResponseEntity.ok(
                average == null ? 0.0 : average
        );
    }
}