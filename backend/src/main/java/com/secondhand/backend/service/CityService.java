package com.secondhand.backend.service;

import com.secondhand.backend.dto.request.CityRequest;
import com.secondhand.backend.dto.response.CityResponse;
import com.secondhand.backend.entity.City;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.CityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CityService {

    private final CityRepository cityRepository;

    public CityService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public List<CityResponse> listAll() {
        return cityRepository.findAll().stream()
                .map(c -> new CityResponse(c.getId(), c.getName()))
                .toList();
    }

    public CityResponse create(CityRequest req) {
        if (cityRepository.existsByName(req.name())) {
            throw new ApiException("این شهر قبلاً وجود دارد", HttpStatus.BAD_REQUEST);
        }
        City saved = cityRepository.save(new City(req.name()));
        return new CityResponse(saved.getId(), saved.getName());
    }

    public void delete(Long id) {
        if (!cityRepository.existsById(id)) {
            throw new ApiException("شهر یافت نشد", HttpStatus.NOT_FOUND);
        }
        cityRepository.deleteById(id);
    }

    public City getEntity(Long id) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new ApiException("شهر یافت نشد", HttpStatus.NOT_FOUND));
    }
}
