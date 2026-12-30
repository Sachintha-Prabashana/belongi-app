package com.belongi.api.modules.auth.dto.response;

import com.belongi.api.modules.user.entity.AccountStatus;
import com.belongi.api.modules.user.entity.UserRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginUserDetailsDTO {
    private Long userId;
    private String fullName;
    private String email;
    private String profileImageUrl;
    private UserRole role;
    private AccountStatus accountStatus;
    private boolean emailVerified;
}
