package com.belongi.api.modules.user.dto.request;

import com.belongi.api.modules.user.entity.AccountStatus;
import com.belongi.api.modules.user.entity.UserRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserAuthDetailsDTO {

    private Long id;
    private String fullName;
    private String email;
    private String passwordHash;
    private UserRole role;
    private AccountStatus accountStatus;
    private boolean emailVerified;
}