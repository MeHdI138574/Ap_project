package com.ap.SecondHandBackend.entity;

import com.ap.SecondHandBackend.enums.Role;
import com.ap.SecondHandBackend.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String name;


    @Column(nullable = false, unique = true)
    private String username;


    @Column(nullable = false)
    private String password;


    @Column(unique = true)
    private String email;


    @Column(unique = true)
    private String phoneNumber;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;


    // آگهی هایی که کاربر ثبت کرده
    @OneToMany(
            mappedBy = "seller",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Advertisement> advertisements = new ArrayList<>();


    // آگهی های مورد علاقه کاربر
    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Favorite> favorites = new ArrayList<>();


    // امتیازهایی که کاربر داده
    @OneToMany(
            mappedBy = "buyer",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Rating> ratingsGiven = new ArrayList<>();


    // امتیازهایی که به عنوان فروشنده گرفته
    @OneToMany(
            mappedBy = "seller",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Rating> ratingsReceived = new ArrayList<>();


    // گفتگوهایی که کاربر در آن حضور دارد
    @OneToMany(
            mappedBy = "buyer",
            cascade = CascadeType.ALL
    )
    @Builder.Default
    private List<Conversation> conversationsAsBuyer = new ArrayList<>();


    @OneToMany(
            mappedBy = "seller",
            cascade = CascadeType.ALL
    )
    @Builder.Default
    private List<Conversation> conversationsAsSeller = new ArrayList<>();

}