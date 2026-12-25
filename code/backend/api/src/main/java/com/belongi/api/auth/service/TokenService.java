package com.belongi.api.auth.service;

import com.belongi.api.user.entity.User;

public interface TokenService {
    String generateAccessToken(User user);
}
