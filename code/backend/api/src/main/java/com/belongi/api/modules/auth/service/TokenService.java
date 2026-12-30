package com.belongi.api.modules.auth.service;

import com.belongi.api.modules.user.dto.request.UserAuthDetailsDTO;

public interface TokenService {
    String generateAccessToken(UserAuthDetailsDTO user);
    String generateRefreshToken();
    String hashRefreshToken(String refreshToken);
}
