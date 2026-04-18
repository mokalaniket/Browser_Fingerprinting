package com.browserfingerprint.portal.dto;

import java.time.Instant;
import java.util.Map;

public record RecentEventSnapshot(
        String eventType,
        String path,
        String url,
        Instant occurredAt,
        Long durationMs,
        Map<String, Object> payload
) {
}
