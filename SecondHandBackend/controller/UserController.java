package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.dto.response.UserResponse;
import com.ap.SecondHandBackend.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {


    private final UserService userService;



    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable Long id
    ){

        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }



    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UserResponse request
    ){

        return ResponseEntity.ok(
                userService.updateUser(id,request)
        );
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id
    ){

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

}