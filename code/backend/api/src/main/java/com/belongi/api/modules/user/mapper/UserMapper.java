package com.belongi.api.modules.user.mapper;

import com.belongi.api.modules.user.dto.request.UserAuthDetailsDTO;
import com.belongi.api.modules.user.dto.request.UserRegistrationReqDTO;
import com.belongi.api.modules.user.dto.response.UserDetailsDTO;
import com.belongi.api.modules.user.dto.response.UserResponseDTO;
import com.belongi.api.modules.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", constant = "USER")
    @Mapping(target = "accountStatus", constant = "ACTIVE")
    @Mapping(target = "emailVerified", constant = "false")
    @Mapping(target = "profileImageUrl", ignore = true)
    @Mapping(target = "profileImageKey", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)

    User toEntity(UserRegistrationReqDTO request);

    UserDetailsDTO toUserDetailsDTO(User user);
    default UserResponseDTO toResponseDTO(User user) {
        return UserResponseDTO.builder()
                .user(toUserDetailsDTO(user))
                .build();
    }

    // when authenticating this use to get data from userservice.
    @Mapping(target = "id", source = "id")
    UserAuthDetailsDTO toAuthDetailsDTO(User user);
}
