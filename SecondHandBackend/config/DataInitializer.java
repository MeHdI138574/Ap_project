package com.ap.SecondHandBackend.config;

import com.ap.SecondHandBackend.entity.City;
import com.ap.SecondHandBackend.entity.User;
import com.ap.SecondHandBackend.enums.Role;
import com.ap.SecondHandBackend.enums.UserStatus;
import com.ap.SecondHandBackend.repository.CategoryRepository;
import com.ap.SecondHandBackend.repository.CityRepository;
import com.ap.SecondHandBackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs once at startup and seeds the minimum data needed to try the system.
 * Safe to run every time - it only inserts data if the tables are empty.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedCities();
        seedCategories();
    }


    private void seedAdmin() {

        if (userRepository.existsByUsername("admin")) {
            return;
        }

        User admin = User.builder()
                .fullName("System Admin")
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .phoneNumber("09000000000")
                .email("admin@secondhand.local")
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.save(admin);
    }


    private void seedCities() {

        if (cityRepository.count() > 0) {
            return;
        }

        for (String name : new String[]{
                "Tehran",
                "Mashhad",
                "Isfahan",
                "Shiraz",
                "Tabriz"
        }) {
            cityRepository.save(
                    City.builder()
                            .name(name)
                            .build()
            );
        }
    }


    private void seedCategories() {

        if (categoryRepository.count() > 0) {
            return;
        }

        for (String name : new String[]{
                "Digital Goods",
                "Home Appliances",
                "Furniture",
                "Vehicles",
                "Clothing",
                "Books"
        }) {
            categoryRepository.save(
                    Category.builder()
                            .name(name)
                            .active(true)
                            .build()
            );
        }
    }
}