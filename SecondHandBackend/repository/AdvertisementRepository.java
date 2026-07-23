package com.ap.SecondHandBackend.repository;


import com.ap.SecondHandBackend.entity.Advertisement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;



public interface AdvertisementRepository
        extends JpaRepository<Advertisement, Long> {


    List<Advertisement> findBySellerId(Long sellerId);


}