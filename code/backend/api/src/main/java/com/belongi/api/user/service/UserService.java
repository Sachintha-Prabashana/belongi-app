package com.belongi.api.user.service;

import com.belongi.api.user.dto.request.UserRegistrationReqDTO;
import com.belongi.api.user.dto.response.UserRegistrationRespDTO;

public interface UserService {
    UserRegistrationRespDTO registerUser(UserRegistrationReqDTO reqDTO);
}
