package com.belongi.api.modules.claim.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ClaimPartyResponseDTO {
    private Long id;
    private String fullName;
    private String profileImageUrl;
}
