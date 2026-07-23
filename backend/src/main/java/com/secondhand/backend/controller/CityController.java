package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.CityRequest;
import com.secondhand.backend.dto.response.CityResponse;
import com.secondhand.backend.service.CityService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping("/api/cities")
    public List<CityResponse> listAll() {
        return cityService.listAll();
    }

    @PostMapping("/api/admin/cities")
    public CityResponse create(@Valid @RequestBody CityRequest req) {
        return cityService.create(req);
    }

    @DeleteMapping("/api/admin/cities/{id}")
    public void delete(@PathVariable Long id) {
        cityService.delete(id);
    }
}
