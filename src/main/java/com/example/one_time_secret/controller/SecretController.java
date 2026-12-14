package com.example.one_time_secret.controller;

import com.example.one_time_secret.dto.CreateSecretRequest;
import com.example.one_time_secret.dto.CreateSecretResponse;
import com.example.one_time_secret.dto.SecretResponse;
import com.example.one_time_secret.service.SecretService;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secrets")
public class SecretController {

    private final SecretService secretService;

    public SecretController(SecretService secretService) {
        this.secretService = secretService;
    }

    @PostMapping
    public ResponseEntity<CreateSecretResponse> createSecret(@Valid @RequestBody CreateSecretRequest request) {
        long ttl = request.ttlSeconds() != null ? request.ttlSeconds() : 300L;

        String id = secretService.createSecret(request.secret(), ttl);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new CreateSecretResponse(id, ttl));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SecretResponse> getSecret(@PathVariable String id) {

        Optional<String> secret = secretService.consumeSecret(id);

        if (secret.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(new SecretResponse(secret.get()));
    }
}