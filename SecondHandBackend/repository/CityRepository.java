package com.ap.SecondHandBackend.repository;


import com.ap.SecondHandBackend.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CityRepository extends JpaRepository<City, Long> {


}