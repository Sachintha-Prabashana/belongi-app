package com.belongi.api.auth.service;

import com.belongi.api.auth.dto.request.LoginReqDTO;
import com.belongi.api.auth.dto.response.LoginResponseDTO;

public interface AuthService {
    LoginResponseDTO login(LoginReqDTO reqDTO, String ipAddress, String userAgent);
}
