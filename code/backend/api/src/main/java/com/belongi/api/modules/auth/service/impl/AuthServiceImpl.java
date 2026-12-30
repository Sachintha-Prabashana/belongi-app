package com.belongi.api.modules.auth.service.impl;

import com.belongi.api.modules.auth.dto.request.LoginReqDTO;
import com.belongi.api.modules.auth.dto.response.LoginResponseDTO;
import com.belongi.api.modules.auth.mapper.AuthMapper;
import com.belongi.api.modules.auth.service.AuthService;
import com.belongi.api.modules.auth.service.TokenService;
import com.belongi.api.common.exception.UnauthorizedException;
import com.belongi.api.config.JwtProperties;
import com.belongi.api.modules.user.dto.request.UserAuthDetailsDTO;
import com.belongi.api.modules.user.entity.AccountStatus;
import com.belongi.api.modules.user.service.UserService;
import com.belongi.api.modules.user.service.UserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserService userService;
    private final UserSessionService userSessionService;
    private final AuthMapper authMapper;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public LoginResponseDTO login(LoginReqDTO reqDTO, String ipAddress, String userAgent) {

        // Retrieve user authentication details
        UserAuthDetailsDTO user = userService
                .getAuthDetailsByEmail(reqDTO.getEmail())
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                reqDTO.getPassword(),
                user.getPasswordHash()
        )) {
            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        // Validate account status
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException(
                    "Your account is not active"
            );
        }

        // Generate access token
        String accessToken = tokenService.generateAccessToken(user);

        // Generate refresh token
        String refreshToken = tokenService.generateRefreshToken();

        // Calculate refresh token expiry
        Instant expiresAt = Instant.now().plusSeconds(
                jwtProperties.getRefreshToken().getExpiration()
        );

        // Create user session
        userSessionService.createSession(
                user.getId(),
                tokenService.hashRefreshToken(refreshToken),
                reqDTO.getDeviceName(),
                reqDTO.getDeviceType(),
                ipAddress,
                userAgent,
                expiresAt
        );

        // Build login response
        return LoginResponseDTO.builder()
                .user(authMapper.toLoginUserDetailsDTO(user))
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(
                        jwtProperties.getAccessToken().getExpiration()
                )
                .build();
    }
}
