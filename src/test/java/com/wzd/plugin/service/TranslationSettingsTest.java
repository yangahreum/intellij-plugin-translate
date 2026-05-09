package com.wzd.plugin.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TranslationSettingsTest {

    @Test
    void state_shouldHaveDefaultValues() {
        TranslationSettings.State state = new TranslationSettings.State();

        assertEquals("", state.apiKey);
        assertEquals(".cache", state.cacheDirectory);
    }

    @Test
    void state_shouldStoreApiKey() {
        TranslationSettings.State state = new TranslationSettings.State();

        state.apiKey = "test-api-key";

        assertEquals("test-api-key", state.apiKey);
    }

    @Test
    void state_shouldStoreCacheDirectory() {
        TranslationSettings.State state = new TranslationSettings.State();

        state.cacheDirectory = "/custom/cache/path";

        assertEquals("/custom/cache/path", state.cacheDirectory);
    }
}