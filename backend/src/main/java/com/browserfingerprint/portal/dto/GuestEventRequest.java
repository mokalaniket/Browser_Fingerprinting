package com.browserfingerprint.portal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record GuestEventRequest(
        @NotBlank String fingerprintId,
        String visitorId,
        @NotBlank String eventType,
        String path,
        String url,
        String title,
        String referrer,
        Long durationMs,
        Map<String, Object> payload,
        @Valid ClientContext clientContext
) {
}
