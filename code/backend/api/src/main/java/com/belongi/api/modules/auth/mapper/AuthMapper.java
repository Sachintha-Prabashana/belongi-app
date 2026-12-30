package com.belongi.api.modules.auth.mapper;

import com.belongi.api.modules.auth.dto.response.LoginUserDetailsDTO;
import com.belongi.api.modules.user.dto.request.UserAuthDetailsDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    @Mapping(target = "userId", source = "id")

    LoginUserDetailsDTO toLoginUserDetailsDTO(UserAuthDetailsDTO user);
}
