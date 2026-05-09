package com.wzd.plugin.service;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TranslationHistoryService {

    private final List<TranslationHistoryRecord> history = new ArrayList<>();
    private int currentIndex = -1;

    public void add(String originalText, String translatedHtml, String filePath, String targetLanguage) {
        add(originalText, translatedHtml, filePath, targetLanguage, false);
    }

    public void add(String originalText, String translatedHtml, String filePath, String targetLanguage, boolean fromCache) {
        if (currentIndex < history.size() - 1) {
            while (history.size() > currentIndex + 1) {
                history.remove(history.size() - 1);
            }
        }

        TranslationHistoryRecord record = new TranslationHistoryRecord();
        record.originalText = originalText;
        record.translatedHtml = translatedHtml;
        record.filePath = filePath;
        record.targetLanguage = targetLanguage;
        record.timestamp = System.currentTimeMillis();
        record.fromCache = fromCache;

        history.add(record);
        currentIndex = history.size() - 1;
    }

    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    public boolean hasNext() {
        return currentIndex < history.size() - 1;
    }

    public @Nullable TranslationHistoryRecord previous() {
        if (hasPrevious()) {
            currentIndex--;
        }
        return getCurrent();
    }

    public @Nullable TranslationHistoryRecord next() {
        if (hasNext()) {
            currentIndex++;
        }
        return getCurrent();
    }

    public @Nullable TranslationHistoryRecord getCurrent() {
        if (currentIndex >= 0 && currentIndex < history.size()) {
            return history.get(currentIndex);
        }
        return null;
    }

    public int getCurrentPosition() {
        return currentIndex + 1;
    }

    public int getTotalCount() {
        return history.size();
    }

    public void clear() {
        history.clear();
        currentIndex = -1;
    }

    public static class TranslationHistoryRecord {
        public String originalText;
        public String translatedHtml;
        public String filePath;
        public String targetLanguage;
        public long timestamp;
        public boolean fromCache;
    }
}
