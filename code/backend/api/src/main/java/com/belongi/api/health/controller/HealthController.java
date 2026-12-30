package com.belongi.api.health.controller;

import com.belongi.api.common.response.ApiResponse;
import com.belongi.api.health.dto.response.HealthResponseDTO;
import com.belongi.api.health.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponseDTO>> getHealth() {
        HealthResponseDTO health = healthService.checkHealth();
        boolean isUp = "UP".equals(health.getStatus());

        ApiResponse<HealthResponseDTO> response = ApiResponse.<HealthResponseDTO>builder()
                .success(isUp)
                .data(health)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity
                .status(isUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
