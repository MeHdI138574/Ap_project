package com.secondhand.backend.security;

import com.secondhand.backend.entity.User;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * ابزار کمکی برای به دست آوردن کاربری که هم اکنون احراز هویت شده (از روی توکن JWT).
 */
@Component
public class CurrentUserProvider {

    private final UserRepository userRepository;

    public CurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ApiException("کاربر وارد سیستم نشده است", HttpStatus.UNAUTHORIZED);
        }
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException("کاربر یافت نشد", HttpStatus.UNAUTHORIZED));
    }
}
