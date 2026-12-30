package com.belongi.api.modules.user.service.impl;

import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ConflictException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.modules.user.dto.request.UserAuthDetailsDTO;
import com.belongi.api.modules.user.dto.request.UserRegistrationReqDTO;
import com.belongi.api.modules.user.dto.response.UserRegistrationRespDTO;
import com.belongi.api.modules.user.dto.response.UserResponseDTO;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.mapper.UserMapper;
import com.belongi.api.modules.user.repository.UserRepository;
import com.belongi.api.modules.user.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserRegistrationRespDTO registerUser(UserRegistrationReqDTO reqDTO) {
        if (!reqDTO.getPassword().equals(reqDTO.getConfirmation_password())) {
            throw new BadRequestException("Password and confirmation password do not match");
        }

        if (userRepository.existsByEmail(reqDTO.getEmail())) {
            throw new ConflictException("Email is already registered");
        }

        User user = userMapper.toEntity(reqDTO);

        user.setPasswordHash(
                passwordEncoder.encode(reqDTO.getPassword())
        );

        userRepository.save(user);

        return UserRegistrationRespDTO.builder()
                .message("Registration successful. Please login to continue.")
                .build();
    }

    @Override
    public UserResponseDTO getUserInfoById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return userMapper.toResponseDTO(user);
    }


    // for connect to authservice
    @Override
    public Optional<UserAuthDetailsDTO> getAuthDetailsByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toAuthDetailsDTO);
    }
}
