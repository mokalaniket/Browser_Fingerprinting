package com.browserfingerprint.portal.dto;

public record ScreenSnapshot(
        Integer width,
        Integer height,
        Integer availWidth,
        Integer availHeight,
        Integer colorDepth,
        Double devicePixelRatio,
        String deviceType
) {
}
