package com.belongi.api.modules.user.service.impl;

import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.entity.UserSession;
import com.belongi.api.modules.user.repository.UserRepository;
import com.belongi.api.modules.user.repository.UserSessionRepository;
import com.belongi.api.modules.user.service.UserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserSessionServiceImpl implements UserSessionService {
    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;

    @Override
    public void createSession(Long userId, String refreshTokenHash, String deviceName, String deviceType, String ipAddress, String userAgent, Instant expiresAt) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Instant now = Instant.now();

        UserSession session = new UserSession();
        session.setUser(user);
        session.setRefreshTokenHash(refreshTokenHash);
        session.setDeviceName(deviceName);
        session.setDeviceType(deviceType);
        try {
            session.setIpAddress(
                    ipAddress != null && !ipAddress.isBlank()
                            ? InetAddress.getByName(ipAddress)
                            : null
            );
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("Invalid IP address", e);
        }
        session.setUserAgent(userAgent);
        session.setExpiresAt(expiresAt);
        session.setLastActiveAt(now);
        session.setCreatedAt(now);

        userSessionRepository.save(session);
    }
}
