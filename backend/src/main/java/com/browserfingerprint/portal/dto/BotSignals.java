package com.browserfingerprint.portal.dto;

public record BotSignals(
        Boolean webdriver,
        Integer pluginsCount,
        Boolean hasPlugins,
        Boolean headlessHint
) {
}
