package com.browserfingerprint.portal.dto;

public record ClientContext(
        String sessionId,
        ScreenSnapshot screen,
        BotSignals botSignals,
        BrowserSnapshot browser,
        Integer hardwareConcurrency,
        Integer deviceMemory,
        Integer maxTouchPoints
) {
}
