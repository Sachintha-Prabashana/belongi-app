package com.belongi.api.user.dto.request;

import com.belongi.api.user.entity.AccountStatus;
import com.belongi.api.user.entity.UserRole;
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