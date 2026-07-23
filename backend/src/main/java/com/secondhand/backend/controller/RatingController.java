package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.RatingRequest;
import com.secondhand.backend.dto.response.RatingResponse;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.UserRepository;
import com.secondhand.backend.security.CurrentUserProvider;
import com.secondhand.backend.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RatingController {

    private final RatingService ratingService;
    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;

    public RatingController(RatingService ratingService, CurrentUserProvider currentUserProvider,
                             UserRepository userRepository) {
        this.ratingService = ratingService;
        this.currentUserProvider = currentUserProvider;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/ads/{adId}/ratings")
    public RatingResponse rate(@PathVariable Long adId, @Valid @RequestBody RatingRequest req) {
        return ratingService.rate(currentUserProvider.getCurrentUser(), adId, req);
    }

    @GetMapping("/api/sellers/{sellerId}/ratings")
    public List<RatingResponse> sellerRatings(@PathVariable Long sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ApiException("کاربر یافت نشد", HttpStatus.NOT_FOUND));
        return ratingService.sellerRatings(seller);
    }
}
