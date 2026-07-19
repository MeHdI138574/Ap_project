package com.ap.SecondHandBackend.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rating {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    @ManyToOne
    @JoinColumn(name="seller_id", nullable=false)
    private User seller;



    @ManyToOne
    @JoinColumn(name="rater_id", nullable=false)
    private User rater;



    @ManyToOne
    @JoinColumn(name="advertisement_id", nullable=false)
    private Advertisement advertisement;



    @Column(nullable=false)
    private Integer score;



    @Column(length=1000)
    private String comment;

}