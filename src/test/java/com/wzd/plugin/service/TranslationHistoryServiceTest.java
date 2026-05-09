package com.wzd.plugin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TranslationHistoryServiceTest {

    private TranslationHistoryService historyService;

    @BeforeEach
    void setUp() {
        historyService = new TranslationHistoryService();
    }

    @Test
    void add_shouldAddRecordToHistory() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");

        assertEquals(1, historyService.getTotalCount());
        assertEquals(1, historyService.getCurrentPosition());
    }

    @Test
    void add_shouldSetCurrentIndexToLast() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        assertEquals(2, historyService.getCurrentPosition());
    }

    @Test
    void add_shouldRemoveFutureHistoryWhenBranching() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        // Navigate back
        historyService.previous();

        // Add new record - should remove "World" history
        historyService.add("New", "<p>새로운</p>", "/path/file3.txt", "Korean");

        assertEquals(2, historyService.getTotalCount());
        assertEquals(2, historyService.getCurrentPosition());
    }

    @Test
    void hasPrevious_shouldReturnTrueWhenNotAtFirst() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        assertTrue(historyService.hasPrevious());
    }

    @Test
    void hasPrevious_shouldReturnFalseAtFirstPosition() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");

        assertFalse(historyService.hasPrevious());
    }

    @Test
    void hasNext_shouldReturnTrueWhenNotAtLast() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        historyService.previous();

        assertTrue(historyService.hasNext());
    }

    @Test
    void hasNext_shouldReturnFalseAtLastPosition() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        assertFalse(historyService.hasNext());
    }

    @Test
    void previous_shouldReturnPreviousRecord() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        TranslationHistoryService.TranslationHistoryRecord record = historyService.previous();

        assertNotNull(record);
        assertEquals("Hello", record.originalText);
        assertEquals("/path/file.txt", record.filePath);
    }

    @Test
    void previous_shouldReturnCurrentRecordWhenAtFirstPosition() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");

        // At first position (index 0), previous() returns current record (no move)
        TranslationHistoryService.TranslationHistoryRecord record = historyService.previous();

        assertNotNull(record);
        assertEquals("Hello", record.originalText);
    }

    @Test
    void next_shouldReturnNextRecord() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        historyService.previous();
        TranslationHistoryService.TranslationHistoryRecord record = historyService.next();

        assertNotNull(record);
        assertEquals("World", record.originalText);
        assertEquals("/path/file2.txt", record.filePath);
    }

    @Test
    void next_shouldReturnCurrentRecordAtLastPosition() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");

        // At last position, next() returns current record (no move)
        TranslationHistoryService.TranslationHistoryRecord record = historyService.next();

        assertNotNull(record);
        assertEquals("Hello", record.originalText);
    }

    @Test
    void getCurrent_shouldReturnCurrentRecord() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        TranslationHistoryService.TranslationHistoryRecord record = historyService.getCurrent();

        assertNotNull(record);
        assertEquals("World", record.originalText);
    }

    @Test
    void getCurrent_shouldReturnNullWhenEmpty() {
        TranslationHistoryService.TranslationHistoryRecord record = historyService.getCurrent();

        assertNull(record);
    }

    @Test
    void getCurrentPosition_shouldReturn0WhenEmpty() {
        assertEquals(0, historyService.getCurrentPosition());
    }

    @Test
    void getTotalCount_shouldReturnZeroWhenEmpty() {
        assertEquals(0, historyService.getTotalCount());
    }

    @Test
    void clear_shouldRemoveAllHistory() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>세계</p>", "/path/file2.txt", "Korean");

        historyService.clear();

        assertEquals(0, historyService.getTotalCount());
        assertEquals(-1, getCurrentIndexAfterClear());
    }

    private int getCurrentIndexAfterClear() {
        // Access internal state through behavior
        return historyService.getCurrentPosition() - 1;
    }

    @Test
    void getCurrentPosition_shouldReturn0AfterClear() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");

        historyService.clear();

        assertEquals(0, historyService.getCurrentPosition());
    }

    @Test
    void record_shouldStoreAllFields() {
        long before = System.currentTimeMillis();
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        long after = System.currentTimeMillis();

        TranslationHistoryService.TranslationHistoryRecord record = historyService.getCurrent();

        assertNotNull(record);
        assertEquals("Hello", record.originalText);
        assertEquals("<p>안녕하세요</p>", record.translatedHtml);
        assertEquals("/path/file.txt", record.filePath);
        assertEquals("Korean", record.targetLanguage);
        assertTrue(record.timestamp >= before && record.timestamp <= after);
    }

    @Test
    void add_withFromCache_shouldSetFromCacheFlag() {
        // Add with fromCache = false (normal translation)
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean", false);
        TranslationHistoryService.TranslationHistoryRecord record1 = historyService.getCurrent();
        assertFalse(record1.fromCache);

        // Add with fromCache = true (cached translation)
        historyService.add("World", "<p>世界</p>", "/path/file2.txt", "Japanese", true);
        TranslationHistoryService.TranslationHistoryRecord record2 = historyService.getCurrent();
        assertTrue(record2.fromCache);
    }

    @Test
    void add_shouldDefaultFromCacheToFalse() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        TranslationHistoryService.TranslationHistoryRecord record = historyService.getCurrent();
        assertFalse(record.fromCache);
    }

    @Test
    void record_fromCacheFlag_shouldBeSettable() {
        TranslationHistoryService.TranslationHistoryRecord record = new TranslationHistoryService.TranslationHistoryRecord();

        record.fromCache = true;
        assertTrue(record.fromCache);

        record.fromCache = false;
        assertFalse(record.fromCache);
    }

    @Test
    void add_withFromCacheTrue_shouldAddToHistory() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean", true);

        assertEquals(1, historyService.getTotalCount());
        assertEquals(1, historyService.getCurrentPosition());
    }

    @Test
    void add_withFromCache_shouldClearFutureHistoryOnBranch() {
        historyService.add("Hello", "<p>안녕하세요</p>", "/path/file.txt", "Korean");
        historyService.add("World", "<p>世界</p>", "/path/file2.txt", "Japanese");

        // Navigate back
        historyService.previous();

        // Add new with fromCache=true - should clear "World"
        historyService.add("New", "<p>새로운</p>", "/path/file3.txt", "Chinese", true);

        assertEquals(2, historyService.getTotalCount());
        assertEquals(2, historyService.getCurrentPosition());
        assertTrue(historyService.getCurrent().fromCache);
    }
}