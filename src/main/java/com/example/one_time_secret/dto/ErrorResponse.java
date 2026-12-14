package com.example.one_time_secret.dto;

import java.time.Instant;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonInclude;

public record ErrorResponse(
        int status,
        String message,
        Instant timestamp,
        @JsonInclude(JsonInclude.Include.NON_NULL) Map<String, String> fieldErrors) {

    public ErrorResponse(int status, String message) {
        this(status, message, Instant.now(), null);
    }
}