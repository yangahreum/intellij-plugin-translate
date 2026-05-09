package com.wzd.plugin.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

public class TranslationCacheService {

    private static final long CACHE_TTL_DAYS = 7;
    private static final String CACHE_PREFIX = "trans_";

    private final Project project;
    private final Gson gson = new Gson();

    public TranslationCacheService(@NotNull Project project) {
        this.project = project;
    }

    public @Nullable String getCache(String originalText, String filePath, String targetLanguage) {
        String cachedHtml = getCacheInternal(originalText, filePath, targetLanguage);
        return cachedHtml;
    }

    public @Nullable String getCacheOnly(String originalText, String filePath, String targetLanguage) {
        return getCacheInternal(originalText, filePath, targetLanguage);
    }

    public @Nullable String getAnyCacheForFile(String filePath, String targetLanguage) {
        Path cacheFile = getCacheFilePath(filePath, targetLanguage);
        if (!Files.exists(cacheFile)) {
            return null;
        }

        try {
            String content = Files.readString(cacheFile, StandardCharsets.UTF_8);
            TranslationCacheRecord record = gson.fromJson(content, TranslationCacheRecord.class);

            if (record == null) {
                return null;
            }

            if (isExpired(record.timestamp)) {
                Files.deleteIfExists(cacheFile);
                return null;
            }

            return record.translatedHtml;
        } catch (IOException e) {
            return null;
        }
    }

    private @Nullable String getCacheInternal(String originalText, String filePath, String targetLanguage) {
        Path cacheFile = getCacheFilePath(filePath, targetLanguage);
        if (!Files.exists(cacheFile)) {
            return null;
        }

        try {
            String content = Files.readString(cacheFile, StandardCharsets.UTF_8);
            TranslationCacheRecord record = gson.fromJson(content, TranslationCacheRecord.class);

            if (record == null) {
                return null;
            }

            if (isExpired(record.timestamp)) {
                Files.deleteIfExists(cacheFile);
                return null;
            }

            if (!record.originalText.equals(originalText)) {
                return null;
            }

            return record.translatedHtml;
        } catch (IOException e) {
            return null;
        }
    }

    public void putCache(String originalText, String translatedHtml, String filePath, String targetLanguage) {
        Path cacheFile = getCacheFilePath(filePath, targetLanguage);

        try {
            Path parentDir = cacheFile.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }

            TranslationCacheRecord record = new TranslationCacheRecord();
            record.originalFilePath = filePath;
            record.originalText = originalText;
            record.translatedHtml = translatedHtml;
            record.targetLanguage = targetLanguage;
            record.timestamp = System.currentTimeMillis();

            String json = gson.toJson(record);
            Files.writeString(cacheFile, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // 캐시 저장 실패 시 계속 진행
        }
    }

    private @NotNull Path getCacheFilePath(String filePath, String targetLanguage) {
        String cacheDir = getCacheDirectoryPath();
        String cacheKey = generateCacheKey(filePath, targetLanguage);
        return Paths.get(cacheDir, CACHE_PREFIX + cacheKey + ".json");
    }

    private @NotNull String getCacheDirectoryPath() {
        TranslationSettings settings = TranslationSettings.getInstance(project);
        String configuredPath = settings.getCacheDirectory();

        if (configuredPath != null && !configuredPath.isBlank()) {
            return configuredPath;
        }

        VirtualFile baseDir = project.getBaseDir();
        if (baseDir != null) {
            return baseDir.getPath() + "/.cache";
        }

        return ".cache";
    }

    private @NotNull String generateCacheKey(String filePath, String targetLanguage) {
        String keyInput = filePath + "|" + targetLanguage;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(keyInput.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return keyInput.hashCode() + "";
        }
    }

    private boolean isExpired(long timestamp) {
        long expireTime = TimeUnit.DAYS.toMillis(CACHE_TTL_DAYS);
        return System.currentTimeMillis() - timestamp > expireTime;
    }

    public static class TranslationCacheRecord {
        public String originalFilePath;
        public String originalText;
        public String translatedHtml;
        public String targetLanguage;
        public long timestamp;
    }
}
