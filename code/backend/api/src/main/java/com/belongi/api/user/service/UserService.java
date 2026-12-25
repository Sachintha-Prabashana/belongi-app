package com.belongi.api.user.service;

import com.belongi.api.user.dto.request.UserAuthDetailsDTO;
import com.belongi.api.user.dto.request.UserRegistrationReqDTO;
import com.belongi.api.user.dto.response.UserRegistrationRespDTO;
import com.belongi.api.user.dto.response.UserResponseDTO;

import java.util.Optional;

public interface UserService {
    UserRegistrationRespDTO registerUser(UserRegistrationReqDTO reqDTO);
    UserResponseDTO getUserInfoById(Long id);

    // get user info when like login . - used in authservice
    Optional<UserAuthDetailsDTO> getAuthDetailsByEmail(String email);

}
