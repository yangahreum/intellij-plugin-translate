package com.wzd.plugin.service;

import com.intellij.openapi.project.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TranslationCacheServiceTest {

    private Project mockProject;

    @BeforeEach
    void setUp() {
        mockProject = mock(Project.class);
    }

    @Test
    void isExpired_shouldReturnTrueWhenOlderThan7Days() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        long oldTimestamp = System.currentTimeMillis() - (8 * 24 * 60 * 60 * 1000);

        java.lang.reflect.Method isExpiredMethod = TranslationCacheService.class.getDeclaredMethod("isExpired", long.class);
        isExpiredMethod.setAccessible(true);
        boolean result = (boolean) isExpiredMethod.invoke(cacheService, oldTimestamp);

        assertTrue(result);
    }

    @Test
    void isExpired_shouldReturnFalseWhenWithin7Days() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        long recentTimestamp = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000);

        java.lang.reflect.Method isExpiredMethod = TranslationCacheService.class.getDeclaredMethod("isExpired", long.class);
        isExpiredMethod.setAccessible(true);
        boolean result = (boolean) isExpiredMethod.invoke(cacheService, recentTimestamp);

        assertFalse(result);
    }

    @Test
    void isExpired_shouldReturnTrueExactly8DaysAgo() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        long eightDaysAgo = System.currentTimeMillis() - (8 * 24 * 60 * 60 * 1000);

        java.lang.reflect.Method isExpiredMethod = TranslationCacheService.class.getDeclaredMethod("isExpired", long.class);
        isExpiredMethod.setAccessible(true);
        boolean result = (boolean) isExpiredMethod.invoke(cacheService, eightDaysAgo);

        assertTrue(result);
    }

    @Test
    void generateCacheKey_shouldGenerateConsistentHash() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        java.lang.reflect.Method generateCacheKeyMethod = TranslationCacheService.class.getDeclaredMethod("generateCacheKey", String.class, String.class);
        generateCacheKeyMethod.setAccessible(true);

        String key1 = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file.txt", "Korean");
        String key2 = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file.txt", "Korean");

        assertEquals(key1, key2);
        assertFalse(key1.isEmpty());
    }

    @Test
    void generateCacheKey_shouldGenerateDifferentKeysForDifferentInputs() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        java.lang.reflect.Method generateCacheKeyMethod = TranslationCacheService.class.getDeclaredMethod("generateCacheKey", String.class, String.class);
        generateCacheKeyMethod.setAccessible(true);

        String key1 = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file1.txt", "Korean");
        String key2 = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file2.txt", "Korean");

        assertNotEquals(key1, key2);
    }

    @Test
    void generateCacheKey_shouldGenerateDifferentKeysForDifferentLanguages() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        java.lang.reflect.Method generateCacheKeyMethod = TranslationCacheService.class.getDeclaredMethod("generateCacheKey", String.class, String.class);
        generateCacheKeyMethod.setAccessible(true);

        String keyKorean = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file.txt", "Korean");
        String keyJapanese = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file.txt", "Japanese");

        assertNotEquals(keyKorean, keyJapanese);
    }

    @Test
    void generateCacheKey_shouldGenerateMd5HashForNormalCase() throws Exception {
        TranslationCacheService cacheService = new TranslationCacheService(mockProject);

        java.lang.reflect.Method generateCacheKeyMethod = TranslationCacheService.class.getDeclaredMethod("generateCacheKey", String.class, String.class);
        generateCacheKeyMethod.setAccessible(true);

        String key = (String) generateCacheKeyMethod.invoke(cacheService, "/path/file.txt", "Korean");

        // MD5 hash should be 32 characters long (hex string)
        assertEquals(32, key.length());
        assertTrue(key.matches("[0-9a-f]+"));
    }

    @Test
    void TranslationCacheRecord_shouldStoreAllFields() {
        TranslationCacheService.TranslationCacheRecord record = new TranslationCacheService.TranslationCacheRecord();

        record.originalFilePath = "/path/file.txt";
        record.originalText = "Hello";
        record.translatedHtml = "<p>안녕하세요</p>";
        record.targetLanguage = "Korean";
        record.timestamp = 123456789L;

        assertEquals("/path/file.txt", record.originalFilePath);
        assertEquals("Hello", record.originalText);
        assertEquals("<p>안녕하세요</p>", record.translatedHtml);
        assertEquals("Korean", record.targetLanguage);
        assertEquals(123456789L, record.timestamp);
    }

    @Test
    void cacheRecord_shouldAllowFieldModification() {
        TranslationCacheService.TranslationCacheRecord record = new TranslationCacheService.TranslationCacheRecord();

        record.originalText = "Original";
        assertEquals("Original", record.originalText);

        record.originalText = "Modified";
        assertEquals("Modified", record.originalText);

        assertEquals(0, record.timestamp);
        record.timestamp = System.currentTimeMillis();
        assertTrue(record.timestamp > 0);
    }
}