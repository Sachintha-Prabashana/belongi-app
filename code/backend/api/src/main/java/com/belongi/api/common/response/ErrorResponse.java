package com.belongi.api.common.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ErrorResponse {

    private boolean success;
    private ErrorData data;
    private Instant timestamp;

    @Getter
    @Builder
    public static class ErrorData {
        private String message;
        private String exception;
    }
}