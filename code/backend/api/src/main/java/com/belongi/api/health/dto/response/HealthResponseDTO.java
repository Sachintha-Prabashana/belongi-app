package com.belongi.api.health.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class HealthResponseDTO {
    private String status;
    private String service;
    private String database;
}
