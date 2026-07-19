package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.dto.request.AdvertisementRequest;
import com.ap.SecondHandBackend.dto.response.AdvertisementResponse;
import com.ap.SecondHandBackend.service.AdvertisementService;


import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;



@RestController
@RequestMapping("/api/advertisements")
@RequiredArgsConstructor
public class AdvertisementController {


    private final AdvertisementService advertisementService;



    @PostMapping
    public ResponseEntity<AdvertisementResponse> create(
            @RequestBody AdvertisementRequest request
    ){

        return ResponseEntity.ok(
                advertisementService.createAdvertisement(request)
        );
    }



    @GetMapping
    public ResponseEntity<List<AdvertisementResponse>> getAll(){

        return ResponseEntity.ok(
                advertisementService.getAllAdvertisements()
        );
    }



    @GetMapping("/{id}")
    public ResponseEntity<AdvertisementResponse> getById(
            @PathVariable Long id
    ){

        return ResponseEntity.ok(
                advertisementService.getAdvertisementById(id)
        );
    }



    @PutMapping("/{id}")
    public ResponseEntity<AdvertisementResponse> update(
            @PathVariable Long id,
            @RequestBody AdvertisementRequest request
    ){

        return ResponseEntity.ok(
                advertisementService.updateAdvertisement(id,request)
        );
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ){

        advertisementService.deleteAdvertisement(id);

        return ResponseEntity.noContent().build();
    }



    @GetMapping("/seller/{id}")
    public ResponseEntity<List<AdvertisementResponse>> sellerAds(
            @PathVariable Long id
    ){

        return ResponseEntity.ok(
                advertisementService.getAdvertisementsBySeller(id)
        );
    }

}