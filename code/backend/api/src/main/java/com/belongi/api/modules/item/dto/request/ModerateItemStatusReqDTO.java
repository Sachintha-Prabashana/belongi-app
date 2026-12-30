package com.belongi.api.modules.item.dto.request;

import com.belongi.api.modules.item.entity.ItemStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModerateItemStatusReqDTO {
    @NotNull(message = "Status is required")
    private ItemStatus status;
}
