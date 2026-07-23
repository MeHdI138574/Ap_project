package com.ap.SecondHandBackend.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    private String text;



    private LocalDateTime createdAt;



    @ManyToOne
    @JoinColumn(name="sender_id")
    private User sender;



    @ManyToOne
    @JoinColumn(name="conversation_id")
    private Conversation conversation;


}