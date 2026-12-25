package com.belongi.api.auth.mapper;

import com.belongi.api.auth.dto.response.LoginUserDetailsDTO;
import com.belongi.api.user.dto.request.UserAuthDetailsDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    @Mapping(target = "userId", source = "id")

    LoginUserDetailsDTO toLoginUserDetailsDTO(UserAuthDetailsDTO user);
}
