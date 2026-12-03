package com.example.one_time_secret.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSecretRequest(
        @NotBlank(message = "Secret must not be blank")
        @Size(max = 10_000, message = "Secret must be at most 10,000 characters")
        String secret,

        @Min(value = 10, message = "TTL must be at least 10 seconds")
        @Max(value = 86_400, message = "TTL must be at most 86,400 seconds (24h)")
        Integer ttlSeconds
) {
}