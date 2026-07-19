package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.dto.response.AdvertisementResponse;
import com.ap.SecondHandBackend.service.AdminReviewService;


import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;



@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {



    private final AdminReviewService adminReviewService;



    @GetMapping("/pending")
    public ResponseEntity<List<AdvertisementResponse>> pending(){

        return ResponseEntity.ok(
                adminReviewService.getPendingAdvertisements()
        );
    }




    @PutMapping("/{id}/approve")
    public ResponseEntity<AdvertisementResponse> approve(
            @PathVariable Long id
    ){

        return ResponseEntity.ok(
                adminReviewService.approveAdvertisement(id)
        );
    }




    @PutMapping("/{id}/reject")
    public ResponseEntity<AdvertisementResponse> reject(
            @PathVariable Long id
    ){

        return ResponseEntity.ok(
                adminReviewService.rejectAdvertisement(id)
        );
    }

}