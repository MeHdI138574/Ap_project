package com.ap.SecondHandBackend.service;


import com.ap.SecondHandBackend.entity.*;
import com.ap.SecondHandBackend.enums.AdvertisementStatus;
import com.ap.SecondHandBackend.repository.AdvertisementRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;


import java.util.List;



@Service
@RequiredArgsConstructor
public class AdvertisementService {



    private final AdvertisementRepository advertisementRepository;



    public List<Advertisement> getAllAdvertisements(){

        return advertisementRepository.findAll();

    }




    public Advertisement getAdvertisementById(Long id){

        return advertisementRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Advertisement not found")
                );

    }





    public Advertisement createAdvertisement(
            Advertisement advertisement
    ){

        advertisement.setStatus(
                AdvertisementStatus.PENDING
        );


        return advertisementRepository.save(advertisement);

    }







    public Advertisement updateAdvertisement(
            Long id,
            Advertisement updatedAdvertisement
    ){


        Advertisement advertisement =
                getAdvertisementById(id);



        advertisement.setTitle(
                updatedAdvertisement.getTitle()
        );


        advertisement.setDescription(
                updatedAdvertisement.getDescription()
        );


        advertisement.setPrice(
                updatedAdvertisement.getPrice()
        );


        advertisement.setCategory(
                updatedAdvertisement.getCategory()
        );


        advertisement.setCity(
                updatedAdvertisement.getCity()
        );



        return advertisementRepository.save(advertisement);

    }








    public void deleteAdvertisement(Long id){


        Advertisement advertisement =
                getAdvertisementById(id);


        advertisementRepository.delete(advertisement);

    }







    public List<Advertisement> getAdvertisementsBySeller(
            Long sellerId
    ){

        return advertisementRepository
                .findBySellerId(sellerId);

    }







    public Advertisement changeStatus(
            Long id,
            AdvertisementStatus status
    ){


        Advertisement advertisement =
                getAdvertisementById(id);



        advertisement.setStatus(status);



        return advertisementRepository.save(advertisement);

    }


}