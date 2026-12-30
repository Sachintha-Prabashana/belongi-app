package com.belongi.api.modules.category.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCategoryStatusReqDTO {

    @NotNull(message = "Active status is required")
    private Boolean isActive;
}
