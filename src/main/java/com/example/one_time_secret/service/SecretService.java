package com.example.one_time_secret.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;

@Service
public class SecretService {

    private static final String KEY_PREFIX = "secret:";
    private static final int TOKEN_BYTE_LENGTH = 24; // 192 bits = 24 bytes -> 32 URL-safe chars

    private final StringRedisTemplate redisTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    public SecretService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String createSecret(String secret, long ttlSeconds) {
        String id = generateId();
        String key = KEY_PREFIX + id;

        // Stores the value AND sets expiration atomically (Redis SET ... EX ...)
        redisTemplate.opsForValue().set(key, secret, Duration.ofSeconds(ttlSeconds));
        return id;
    }

    public Optional<String> consumeSecret(String id) {
        return Optional.ofNullable(redisTemplate.opsForValue().getAndDelete(KEY_PREFIX + id));
    }

    private String generateId() {
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}