package com.secondhand.backend.service;

import com.secondhand.backend.dto.request.RatingRequest;
import com.secondhand.backend.dto.response.RatingResponse;
import com.secondhand.backend.entity.Advertisement;
import com.secondhand.backend.entity.Rating;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.RatingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * منطق امتیازدهی به فروشنده پس از انجام معامله روی یک آگهی.
 */
@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final AdvertisementService advertisementService;

    public RatingService(RatingRepository ratingRepository, AdvertisementService advertisementService) {
        this.ratingRepository = ratingRepository;
        this.advertisementService = advertisementService;
    }

    public RatingResponse rate(User rater, Long adId, RatingRequest req) {
        Advertisement ad = advertisementService.getEntity(adId);
        User seller = ad.getOwner();

        if (seller.getId().equals(rater.getId())) {
            throw new ApiException("نمی‌توانید به آگهی خودتان امتیاز بدهید", HttpStatus.BAD_REQUEST);
        }
        if (ratingRepository.existsByAdvertisementAndRater(ad, rater)) {
            throw new ApiException("شما قبلاً به این آگهی امتیاز داده‌اید", HttpStatus.BAD_REQUEST);
        }

        Rating rating = new Rating();
        rating.setAdvertisement(ad);
        rating.setRater(rater);
        rating.setSeller(seller);
        rating.setScore(req.score());
        rating.setComment(req.comment());

        Rating saved = ratingRepository.save(rating);
        return new RatingResponse(saved.getId(), saved.getScore(), saved.getComment(),
                rater.getUsername(), saved.getCreatedAt());
    }

    public List<RatingResponse> sellerRatings(User seller) {
        return ratingRepository.findBySeller(seller).stream()
                .map(r -> new RatingResponse(r.getId(), r.getScore(), r.getComment(),
                        r.getRater().getUsername(), r.getCreatedAt()))
                .toList();
    }
}
