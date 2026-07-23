package com.ap.SecondHandBackend.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdImage {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    private String path;



    @ManyToOne
    @JoinColumn(name="advertisement_id")
    private Advertisement advertisement;

}