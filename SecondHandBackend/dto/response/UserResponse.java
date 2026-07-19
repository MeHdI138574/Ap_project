package com.ap.SecondHandBackend.dto.response;

import com.ap.SecondHandBackend.entity.Role;
import com.ap.SecondHandBackend.entity.AccountStatus;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;

    private String name;

    private String username;

    private String phone;

    private String email;

    private Role role;

    private AccountStatus status;
}