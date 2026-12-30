package com.belongi.api.modules.user.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserDetailsDTO {
    private long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String profileImageUrl;
    private boolean emailVerified;
}
