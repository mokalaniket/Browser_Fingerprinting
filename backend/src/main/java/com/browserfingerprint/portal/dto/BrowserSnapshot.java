package com.browserfingerprint.portal.dto;

public record BrowserSnapshot(
        String userAgent,
        String language,
        String platform,
        String timezone,
        String browserType,
        String osType,
        String osVersion
) {
}
