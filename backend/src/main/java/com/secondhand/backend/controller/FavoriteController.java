package com.secondhand.backend.controller;

import com.secondhand.backend.dto.response.AdvertisementSummaryResponse;
import com.secondhand.backend.security.CurrentUserProvider;
import com.secondhand.backend.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final CurrentUserProvider currentUserProvider;

    public FavoriteController(FavoriteService favoriteService, CurrentUserProvider currentUserProvider) {
        this.favoriteService = favoriteService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public List<AdvertisementSummaryResponse> myFavorites() {
        return favoriteService.myFavorites(currentUserProvider.getCurrentUser());
    }

    @PostMapping("/{adId}")
    public void add(@PathVariable Long adId) {
        favoriteService.add(currentUserProvider.getCurrentUser(), adId);
    }

    @DeleteMapping("/{adId}")
    public void remove(@PathVariable Long adId) {
        favoriteService.remove(currentUserProvider.getCurrentUser(), adId);
    }
}
