package com.belongi.api.modules.user.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponseDTO {
    private UserDetailsDTO user;
}
