package com.belongi.api.modules.auth.service;

import com.belongi.api.modules.auth.dto.request.LoginReqDTO;
import com.belongi.api.modules.auth.dto.response.LoginResponseDTO;

public interface AuthService {
    LoginResponseDTO login(LoginReqDTO reqDTO, String ipAddress, String userAgent);
}
