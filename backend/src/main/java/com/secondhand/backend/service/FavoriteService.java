package com.secondhand.backend.service;

import com.secondhand.backend.dto.response.AdvertisementSummaryResponse;
import com.secondhand.backend.entity.Advertisement;
import com.secondhand.backend.entity.AdImage;
import com.secondhand.backend.entity.Favorite;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.FavoriteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * مدیریت علاقه‌مندی‌های کاربر: افزودن، حذف و مشاهده لیست.
 */
@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final AdvertisementService advertisementService;

    public FavoriteService(FavoriteRepository favoriteRepository, AdvertisementService advertisementService) {
        this.favoriteRepository = favoriteRepository;
        this.advertisementService = advertisementService;
    }

    public void add(User user, Long adId) {
        Advertisement ad = advertisementService.getEntity(adId);
        if (favoriteRepository.existsByUserAndAdvertisement(user, ad)) {
            throw new ApiException("این آگهی قبلاً به علاقه‌مندی‌ها اضافه شده است", HttpStatus.BAD_REQUEST);
        }
        favoriteRepository.save(new Favorite(user, ad));
    }

    public void remove(User user, Long adId) {
        Advertisement ad = advertisementService.getEntity(adId);
        Favorite favorite = favoriteRepository.findByUserAndAdvertisement(user, ad)
                .orElseThrow(() -> new ApiException("این آگهی در علاقه‌مندی‌ها نیست", HttpStatus.NOT_FOUND));
        favoriteRepository.delete(favorite);
    }

    public List<AdvertisementSummaryResponse> myFavorites(User user) {
        return favoriteRepository.findByUser(user).stream()
                .map(Favorite::getAdvertisement)
                .map(ad -> {
                    String thumbnail = ad.getImages().isEmpty() ? null : ad.getImages().get(0).getPath();
                    return new AdvertisementSummaryResponse(
                            ad.getId(), ad.getTitle(), ad.getPrice(),
                            ad.getCategory().getName(), ad.getCity().getName(),
                            ad.getStatus().name(), thumbnail, ad.getCreatedAt()
                    );
                })
                .toList();
    }
}
