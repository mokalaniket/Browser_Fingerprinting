package com.browserfingerprint.portal.dto;

import jakarta.validation.constraints.NotBlank;

public record GuestStitchRequest(
        @NotBlank String fingerprintId,
        @NotBlank String userId
) {
}
