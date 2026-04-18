package com.browserfingerprint.portal.dto;

import java.util.List;

public record GuestDashboardResponse(
        long totalSessions,
        long totalEvents,
        List<GuestSessionResponse> recentSessions,
        List<GuestEventResponse> recentEvents
) {
}
