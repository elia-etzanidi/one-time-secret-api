package com.example.one_time_secret.controller;

import com.example.one_time_secret.dto.CreateSecretRequest;
import com.example.one_time_secret.dto.CreateSecretResponse;
import com.example.one_time_secret.dto.SecretResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secrets")
public class SecretController {
    
    @PostMapping
    public ResponseEntity<CreateSecretResponse> createSecret(@Valid @RequestBody CreateSecretRequest request) {
        long ttl = request.ttlSeconds() != null ? request.ttlSeconds() : 300L;

        // Temporary. Will store in Redis
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new CreateSecretResponse("temp_id", ttl));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SecretResponse> getSecret(@PathVariable String id) {
        
        // Temporary. Will fetch from Redis
        return ResponseEntity.ok(
            new SecretResponse("secret-text")
        );
    }
}