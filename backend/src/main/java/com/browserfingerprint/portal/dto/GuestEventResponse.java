package com.browserfingerprint.portal.dto;

import java.time.Instant;

public record GuestEventResponse(
        String eventId,
        String sessionId,
        String fingerprintId,
        String eventType,
        Instant occurredAt,
        int botScore
) {
}
