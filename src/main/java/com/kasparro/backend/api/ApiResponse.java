package com.kasparro.backend.api;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ApiResponse<T> {
    private String requestId;
    private long latencyMs;
    private T data;

    public static <T> ApiResponse<T> success(T data, long startTime) {
        return ApiResponse.<T>builder()
                .requestId(UUID.randomUUID().toString())
                .latencyMs(System.currentTimeMillis() - startTime)
                .data(data)
                .build();
    }
}
