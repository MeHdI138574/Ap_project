package com.secondhand.backend.service;

import com.secondhand.backend.dto.request.AdvertisementCreateRequest;
import com.secondhand.backend.dto.request.AdvertisementUpdateRequest;
import com.secondhand.backend.dto.response.AdvertisementResponse;
import com.secondhand.backend.dto.response.AdvertisementSummaryResponse;
import com.secondhand.backend.dto.response.CategoryResponse;
import com.secondhand.backend.dto.response.CityResponse;
import com.secondhand.backend.entity.*;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.AdvertisementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * منطق اصلی مدیریت آگهی‌ها: ثبت، ویرایش، حذف، جست‌وجو و فیلتر.
 * هر آگهی جدید ابتدا در وضعیت PENDING قرار می‌گیرد تا مدیر بررسی کند.
 */
@Service
public class AdvertisementService {

    private final AdvertisementRepository advertisementRepository;
    private final CategoryService categoryService;
    private final CityService cityService;

    public AdvertisementService(AdvertisementRepository advertisementRepository,
                                 CategoryService categoryService,
                                 CityService cityService) {
        this.advertisementRepository = advertisementRepository;
        this.categoryService = categoryService;
        this.cityService = cityService;
    }

    public AdvertisementResponse create(User owner, AdvertisementCreateRequest req) {
        Advertisement ad = new Advertisement();
        ad.setTitle(req.title());
        ad.setDescription(req.description());
        ad.setPrice(req.price());
        ad.setCategory(categoryService.getEntity(req.categoryId()));
        ad.setCity(cityService.getEntity(req.cityId()));
        ad.setOwner(owner);
        ad.setStatus(AdStatus.PENDING);

        if (req.imagePaths() != null) {
            for (String path : req.imagePaths()) {
                ad.getImages().add(new AdImage(path, ad));
            }
        }

        Advertisement saved = advertisementRepository.save(ad);
        return toResponse(saved);
    }

    public AdvertisementResponse update(User currentUser, Long adId, AdvertisementUpdateRequest req) {
        Advertisement ad = getEntity(adId);
        if (!ad.getOwner().getId().equals(currentUser.getId())) {
            throw new ApiException("فقط صاحب آگهی می‌تواند آن را ویرایش کند", HttpStatus.FORBIDDEN);
        }
        if (ad.getStatus() == AdStatus.DELETED || ad.getStatus() == AdStatus.SOLD) {
            throw new ApiException("این آگهی دیگر قابل ویرایش نیست", HttpStatus.BAD_REQUEST);
        }

        ad.setTitle(req.title());
        ad.setDescription(req.description());
        ad.setPrice(req.price());
        ad.setCategory(categoryService.getEntity(req.categoryId()));
        ad.setCity(cityService.getEntity(req.cityId()));
        // بعد از ویرایش، آگهی مجدداً برای بررسی مدیر به صف PENDING می‌رود
        ad.setStatus(AdStatus.PENDING);
        ad.setRejectionReason(null);

        return toResponse(advertisementRepository.save(ad));
    }

    public void delete(User currentUser, Long adId) {
        Advertisement ad = getEntity(adId);
        boolean isOwner = ad.getOwner().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ApiException("اجازه حذف این آگهی را ندارید", HttpStatus.FORBIDDEN);
        }
        ad.setStatus(AdStatus.DELETED);
        advertisementRepository.save(ad);
    }

    public AdvertisementResponse markAsSold(User currentUser, Long adId) {
        Advertisement ad = getEntity(adId);
        if (!ad.getOwner().getId().equals(currentUser.getId())) {
            throw new ApiException("فقط صاحب آگهی می‌تواند وضعیت فروش رفته را تنظیم کند", HttpStatus.FORBIDDEN);
        }
        ad.setStatus(AdStatus.SOLD);
        return toResponse(advertisementRepository.save(ad));
    }

    public AdvertisementResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    public Advertisement getEntity(Long id) {
        return advertisementRepository.findById(id)
                .orElseThrow(() -> new ApiException("آگهی یافت نشد", HttpStatus.NOT_FOUND));
    }

    /**
     * جست‌وجو و فیلتر ترکیبی در میان آگهی‌های فعال (ACTIVE). همه پارامترها اختیاری هستند.
     */
    public List<AdvertisementSummaryResponse> search(String keyword, Long categoryId, Long cityId,
                                                       Double minPrice, Double maxPrice, String sort) {
        List<Advertisement> ads = advertisementRepository.findByStatus(AdStatus.ACTIVE);

        List<Advertisement> filtered = ads.stream()
                .filter(a -> keyword == null || keyword.isBlank()
                        || a.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || a.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .filter(a -> categoryId == null || a.getCategory().getId().equals(categoryId))
                .filter(a -> cityId == null || a.getCity().getId().equals(cityId))
                .filter(a -> minPrice == null || a.getPrice() >= minPrice)
                .filter(a -> maxPrice == null || a.getPrice() <= maxPrice)
                .collect(java.util.stream.Collectors.toList());

        Comparator<Advertisement> comparator = switch (sort == null ? "newest" : sort) {
            case "price_asc" -> Comparator.comparingDouble(Advertisement::getPrice);
            case "price_desc" -> Comparator.comparingDouble(Advertisement::getPrice).reversed();
            default -> Comparator.comparing(Advertisement::getCreatedAt).reversed();
        };
        filtered.sort(comparator);

        return filtered.stream().map(this::toSummary).toList();
    }

    public List<AdvertisementSummaryResponse> myAds(User owner) {
        return advertisementRepository.findByOwner(owner).stream()
                .sorted(Comparator.comparing(Advertisement::getCreatedAt).reversed())
                .map(this::toSummary)
                .toList();
    }

    public List<AdvertisementSummaryResponse> pendingAds() {
        return advertisementRepository.findByStatus(AdStatus.PENDING).stream()
                .map(this::toSummary)
                .toList();
    }

    public AdvertisementResponse toResponse(Advertisement ad) {
        List<String> images = ad.getImages().stream().map(AdImage::getPath).toList();
        return new AdvertisementResponse(
                ad.getId(), ad.getTitle(), ad.getDescription(), ad.getPrice(),
                ad.getStatus().name(), ad.getRejectionReason(),
                new CategoryResponse(ad.getCategory().getId(), ad.getCategory().getName()),
                new CityResponse(ad.getCity().getId(), ad.getCity().getName()),
                null, // مقدار owner در کنترلر با AuthService.toUserResponse پر می‌شود
                images, ad.getCreatedAt()
        );
    }

    private AdvertisementSummaryResponse toSummary(Advertisement ad) {
        String thumbnail = ad.getImages().isEmpty() ? null : ad.getImages().get(0).getPath();
        return new AdvertisementSummaryResponse(
                ad.getId(), ad.getTitle(), ad.getPrice(),
                ad.getCategory().getName(), ad.getCity().getName(),
                ad.getStatus().name(), thumbnail, ad.getCreatedAt()
        );
    }
}
