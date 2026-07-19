package com.ap.SecondHandBackend.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Conversation {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    @ManyToOne
    private User buyer;



    @ManyToOne
    private User seller;



    @ManyToOne
    private Advertisement advertisement;



    @OneToMany(
            mappedBy = "conversation",
            cascade = CascadeType.ALL
    )
    @Builder.Default
    private List<Message> messages = new ArrayList<>();

}