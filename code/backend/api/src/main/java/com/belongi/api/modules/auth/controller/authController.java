package com.belongi.api.modules.auth.controller;

import com.belongi.api.modules.auth.dto.request.LoginReqDTO;
import com.belongi.api.modules.auth.dto.response.LoginResponseDTO;
import com.belongi.api.modules.auth.service.AuthService;
import com.belongi.api.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class authController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginReqDTO request,
            HttpServletRequest httpRequest
    ) {

        String ipAddress = httpRequest.getRemoteAddr();

        String userAgent = httpRequest.getHeader("User-Agent");

        LoginResponseDTO result = authService.login(
                request,
                ipAddress,
                userAgent
        );

        ApiResponse<LoginResponseDTO> response =
                ApiResponse.<LoginResponseDTO>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build();

        return ResponseEntity.ok(response);
    }
}
