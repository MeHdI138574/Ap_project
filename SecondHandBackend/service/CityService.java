package com.ap.SecondHandBackend.service;

import com.ap.SecondHandBackend.entity.City;
import com.ap.SecondHandBackend.repository.CityRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class CityService {


    private final CityRepository cityRepository;



    public List<City> getAllCities(){

        return cityRepository.findAll();

    }




    public City getCityById(Long id){

        return cityRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("City not found")
                );

    }




    public City createCity(City city){

        return cityRepository.save(city);

    }




    public City updateCity(Long id, City updatedCity){

        City city = getCityById(id);


        city.setName(updatedCity.getName());


        return cityRepository.save(city);

    }




    public void deleteCity(Long id){

        City city = getCityById(id);

        cityRepository.delete(city);

    }

}