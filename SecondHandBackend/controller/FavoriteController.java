package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.dto.response.AdvertisementResponse;
import com.ap.SecondHandBackend.security.UserPrincipal;
import com.ap.SecondHandBackend.service.AdvertisementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {


    private final FavoriteService favoriteService;
    private final AdvertisementService advertisementService;



    @GetMapping
    public ResponseEntity<List<AdvertisementResponse>> getMyFavorites(
            @AuthenticationPrincipal UserPrincipal principal
    ){

        List<AdvertisementResponse> result =
                favoriteService
                        .getUserFavorites(principal.getId())
                        .stream()
                        .map(f -> advertisementService.toResponse(
                                f.getAdvertisement()
                        ))
                        .toList();


        return ResponseEntity.ok(result);

    }




    @PostMapping("/{advertisementId}")
    public ResponseEntity<Void> add(
            @PathVariable Long advertisementId,
            @AuthenticationPrincipal UserPrincipal principal
    ){

        favoriteService.add(
                principal.getUser(),
                advertisementId
        );


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();

    }




    @DeleteMapping("/{advertisementId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long advertisementId,
            @AuthenticationPrincipal UserPrincipal principal
    ){

        favoriteService.remove(
                principal.getUser(),
                advertisementId
        );


        return ResponseEntity.noContent().build();

    }

}