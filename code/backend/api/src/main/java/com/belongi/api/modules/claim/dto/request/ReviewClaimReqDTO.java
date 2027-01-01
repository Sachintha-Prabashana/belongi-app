package com.belongi.api.modules.claim.dto.request;

import com.belongi.api.modules.claim.entity.ClaimStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewClaimReqDTO {

    @NotNull(message = "Decision is required (APPROVED or REJECTED)")
    private ClaimStatus decision;

    @Size(max = 1000, message = "Review note must not exceed 1000 characters")
    private String reviewNote;
}
