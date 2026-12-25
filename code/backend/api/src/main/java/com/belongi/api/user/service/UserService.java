package com.belongi.api.user.service;

import com.belongi.api.user.dto.request.UserRegistrationReqDTO;
import com.belongi.api.user.dto.response.UserRegistrationRespDTO;
import com.belongi.api.user.dto.response.UserResponseDTO;

public interface UserService {
    UserRegistrationRespDTO registerUser(UserRegistrationReqDTO reqDTO);
    UserResponseDTO getUserInfoById(Long id);
}
