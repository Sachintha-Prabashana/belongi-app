package com.belongi.api.modules.auth.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponseDTO {

    private LoginUserDetailsDTO user;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
}