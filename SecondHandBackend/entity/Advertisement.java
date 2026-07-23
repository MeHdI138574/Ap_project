package com.ap.SecondHandBackend.entity;

import com.ap.SecondHandBackend.enums.AdvertisementStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;
@Entity
@Table(name = "advertisements")
@Data
public class Advertisement {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String title;


    @Column(length = 2000)
    private String description;


    private Double price;



    @Enumerated(EnumType.STRING)
    private AdvertisementStatus status;



    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User seller;



    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;



    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;



    @OneToMany(
            mappedBy = "advertisement",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private java.util.List<AdvertisementImage> images;



    @PrePersist
    public void prePersist(){

        if(status == null){
            status = AdvertisementStatus.PENDING;
        }

    }

}