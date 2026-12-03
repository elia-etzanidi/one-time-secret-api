package com.example.one_time_secret.dto;

public record CreateSecretResponse(
        String id,
        long expiresInSeconds
) {
}