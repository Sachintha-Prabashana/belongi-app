package com.belongi.api.modules.claim.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyHandoverReqDTO {

    @NotBlank(message = "Handover code is required")
    @Pattern(regexp = "^\\d{6}$", message = "Handover code must be exactly 6 digits")
    private String handoverCode;
}
