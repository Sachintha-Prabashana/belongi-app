package com.belongi.api.health.service.impl;

import com.belongi.api.health.dto.response.HealthResponseDTO;
import com.belongi.api.health.service.HealthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    private static final int DB_VALIDATION_TIMEOUT_SECONDS = 2;

    private final DataSource dataSource;

    @Value("${spring.application.name:belongi-api}")
    private String serviceName;

    @Override
    public HealthResponseDTO checkHealth() {
        boolean dbUp = isDatabaseReachable();
        return HealthResponseDTO.builder()
                .status(dbUp ? "UP" : "DOWN")
                .service(serviceName)
                .database(dbUp ? "UP" : "DOWN")
                .build();
    }

    private boolean isDatabaseReachable() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(DB_VALIDATION_TIMEOUT_SECONDS);
        } catch (Exception ex) {
            log.warn("Health check database probe failed: {}", ex.getMessage());
            return false;
        }
    }
}
