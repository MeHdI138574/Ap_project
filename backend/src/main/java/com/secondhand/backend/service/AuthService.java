package com.secondhand.backend.service;

import com.secondhand.backend.dto.request.LoginRequest;
import com.secondhand.backend.dto.request.RegisterRequest;
import com.secondhand.backend.dto.response.LoginResponse;
import com.secondhand.backend.dto.response.UserResponse;
import com.secondhand.backend.entity.Role;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.entity.UserStatus;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.RatingRepository;
import com.secondhand.backend.repository.UserRepository;
import com.secondhand.backend.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * منطق اصلی مربوط به ثبت‌نام و ورود (احراز هویت).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RatingRepository ratingRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, RatingRepository ratingRepository,
                        PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.ratingRepository = ratingRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public UserResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new ApiException("این نام کاربری قبلاً توسط فرد دیگری گرفته شده است", HttpStatus.BAD_REQUEST);
        }
        if (userRepository.existsByPhoneNumber(req.phoneNumber())) {
            throw new ApiException("این شماره تماس قبلاً ثبت شده است", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setFullName(req.fullName());
        user.setUsername(req.username());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setPhoneNumber(req.phoneNumber());
        user.setEmail(req.email());
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new ApiException("نام کاربری یا رمز عبور اشتباه است", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ApiException("نام کاربری یا رمز عبور اشتباه است", HttpStatus.UNAUTHORIZED);
        }

        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ApiException("حساب کاربری شما توسط مدیر مسدود شده است", HttpStatus.FORBIDDEN);
        }

        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getFullName(), user.getRole().name());
    }

    public UserResponse toUserResponse(User user) {
        var ratings = ratingRepository.findBySeller(user);
        double avg = ratings.isEmpty() ? 0.0 : ratings.stream().mapToInt(r -> r.getScore()).average().orElse(0.0);
        return new UserResponse(
                user.getId(), user.getUsername(), user.getFullName(), user.getPhoneNumber(),
                user.getEmail(), user.getRole().name(), user.getStatus().name(),
                Math.round(avg * 10) / 10.0, ratings.size()
        );
    }
}
