package com.belongi.api.user.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponseDTO {
    private UserDetailsDTO user;
}
