package com.belongi.api.common.response;

import java.time.Instant;

public class ApiResponse<T> {
    private boolean success;
    private T data;
    private Instant timestamp;
}
