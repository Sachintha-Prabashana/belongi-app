package com.belongi.api.modules.user.controller;

import com.belongi.api.common.response.ApiResponse;
import com.belongi.api.modules.user.dto.request.UserRegistrationReqDTO;
import com.belongi.api.modules.user.dto.response.UserRegistrationRespDTO;
import com.belongi.api.modules.user.dto.response.UserResponseDTO;
import com.belongi.api.modules.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PathPatternRequestMatcher.Builder builder;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserRegistrationRespDTO>> registerUser(@Valid @RequestBody UserRegistrationReqDTO reqDTO) {
        UserRegistrationRespDTO response = userService.registerUser(reqDTO);

        ApiResponse<UserRegistrationRespDTO> apiResponse =
                ApiResponse.<UserRegistrationRespDTO>builder()
                        .success(true)
                        .data(response)
                        .timestamp(Instant.now())
                        .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);

    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserInfoById(@PathVariable Long userId) {
        UserResponseDTO result = userService.getUserInfoById(userId);

        ApiResponse<UserResponseDTO> response =
                ApiResponse.<UserResponseDTO>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build();

        return ResponseEntity.ok(response);
    }

}
