package com.ap.SecondHandBackend.repository;

import com.ap.SecondHandBackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

}