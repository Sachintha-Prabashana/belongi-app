package com.belongi.api.auth.service;

import com.belongi.api.user.dto.request.UserAuthDetailsDTO;

public interface TokenService {
    String generateAccessToken(UserAuthDetailsDTO user);
    String generateRefreshToken();
    String hashRefreshToken(String refreshToken);
}
