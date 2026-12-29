package com.example.one_time_secret.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class) // Tells JUnit to create the @Mock objects
public class SecretServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private SecretService secretService;

    @BeforeEach // Runs before every @Test
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        secretService = new SecretService(redisTemplate);
    }

    @Test
    void createSecret_storesValueWithPrefixAndTtl() {
        String id = secretService.createSecret("my-secret", 60);
        assertThat(id).isNotBlank();
        verify(valueOperations).set("secret:" + id, "my-secret", Duration.ofSeconds(60));
    }

    @Test
    void consumeSecret_returnsSecretWhenPresent() {
        when(valueOperations.getAndDelete("secret:abc123")).thenReturn("top-secret");
        Optional<String> result = secretService.consumeSecret("abc123");
        assertThat(result).contains("top-secret");
    }

    @Test
    void consumeSecret_returnsEmptyWhenMissing() {
        when(valueOperations.getAndDelete("secret:missing")).thenReturn(null);
        Optional<String> result = secretService.consumeSecret("missing");
        assertThat(result).isEmpty();
        verify(valueOperations).getAndDelete("secret:missing");
    }

}
