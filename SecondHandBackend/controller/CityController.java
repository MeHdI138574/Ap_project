package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.entity.City;
import com.ap.SecondHandBackend.repository.CityRepository;


import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/cities")
@RequiredArgsConstructor
public class CityController {



    private final CityRepository cityRepository;



    @GetMapping
    public List<City> getAll(){

        return cityRepository.findAll();

    }



    @PostMapping
    public City create(
            @RequestBody City city
    ){

        return cityRepository.save(city);

    }

}