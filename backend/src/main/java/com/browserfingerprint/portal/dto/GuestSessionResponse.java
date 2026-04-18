package com.browserfingerprint.portal.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record GuestSessionResponse(
        String id,
        String fingerprintId,
        Instant firstSeen,
        Instant lastSeen,
        String firstIp,
        String lastIp,
        String lastEventType,
        String lastPath,
        String lastUrl,
        long eventCount,
        int botScore,
        String stitchedUserId,
        BrowserSnapshot browser,
        ScreenSnapshot screen,
        BotSignals botSignals,
        List<RecentEventSnapshot> recentEvents,
        List<String> fingerprintHistory,
        Map<String, Object> metadata
) {
}
