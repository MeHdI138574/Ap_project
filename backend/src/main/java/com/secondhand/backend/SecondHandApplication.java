package com.secondhand.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * نقطه ورود اصلی برنامه Backend (Spring Boot).
 * اجرای این کلاس، سرور را روی پورتی که در application.properties مشخص شده بالا می‌آورد.
 */
@SpringBootApplication
public class SecondHandApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandApplication.class, args);
    }
}
