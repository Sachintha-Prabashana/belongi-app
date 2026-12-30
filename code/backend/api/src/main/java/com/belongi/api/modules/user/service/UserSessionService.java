package com.belongi.api.modules.user.service;

import java.time.Instant;

public interface UserSessionService {
    void createSession(
            Long userId,
            String refreshTokenHash,
            String deviceName,
            String deviceType,
            String ipAddress,
            String userAgent,
            Instant expiresAt
    );
}
