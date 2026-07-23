package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CityRequest(
        @NotBlank(message = "نام شهر الزامی است") String name
) {
}
