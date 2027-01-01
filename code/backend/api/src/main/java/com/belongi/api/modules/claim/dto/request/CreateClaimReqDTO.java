package com.belongi.api.modules.claim.dto.request;

import com.belongi.api.modules.claim.entity.OwnershipProofType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreateClaimReqDTO {

    @NotNull(message = "Item ID is required")
    @Positive(message = "Item ID must be positive")
    private Long itemId;

    @Positive(message = "Lost item ID must be positive")
    private Long lostItemId;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Size(max = 200, message = "Lost location must not exceed 200 characters")
    private String lostLocation;

    @PastOrPresent(message = "Lost date cannot be in the future")
    private LocalDate lostDate;

    @NotBlank(message = "Identifying details are required")
    @Size(max = 2000, message = "Identifying details must not exceed 2000 characters")
    private String identifyingDetails;

    private OwnershipProofType ownershipProofType;
}
