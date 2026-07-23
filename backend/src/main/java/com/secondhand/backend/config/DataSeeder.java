package com.secondhand.backend.config;

import com.secondhand.backend.entity.Category;
import com.secondhand.backend.entity.City;
import com.secondhand.backend.entity.Role;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.entity.UserStatus;
import com.secondhand.backend.repository.CategoryRepository;
import com.secondhand.backend.repository.CityRepository;
import com.secondhand.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * این کلاس هنگام بالا آمدن برنامه (فقط یک بار، اگر داده‌ها خالی باشند) چند داده اولیه
 * می‌سازد: یک حساب مدیر پیش‌فرض، چند دسته‌بندی و چند شهر. بدون این داده‌ها، هیچ‌کس
 * نمی‌تواند وارد پنل مدیریت شود یا هنگام ثبت آگهی دسته‌بندی/شهر انتخاب کند.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CityRepository cityRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                       CityRepository cityRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.cityRepository = cityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedCategories();
        seedCities();
    }

    private void seedAdmin() {
        if (userRepository.existsByUsername("admin")) {
            return;
        }
        User admin = new User();
        admin.setFullName("مدیر سیستم");
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setPhoneNumber("00000000000");
        admin.setEmail("admin@secondhand.local");
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        userRepository.save(admin);
        System.out.println(">> حساب مدیر پیش‌فرض ساخته شد: admin / admin123");
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) {
            return;
        }
        List<String> names = List.of("موبایل و تبلت", "لپ‌تاپ و کامپیوتر", "لوازم خانه", "وسیله نقلیه", "کتاب و لوازم تحصیلی", "پوشاک");
        names.forEach(n -> categoryRepository.save(new Category(n)));
    }

    private void seedCities() {
        if (cityRepository.count() > 0) {
            return;
        }
        List<String> names = List.of("تهران", "مشهد", "اصفهان", "شیراز", "تبریز");
        names.forEach(n -> cityRepository.save(new City(n)));
    }
}
