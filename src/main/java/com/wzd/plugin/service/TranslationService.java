package com.wzd.plugin.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.intellij.openapi.project.Project;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

public class TranslationService {

    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";
    private static final String DETECT_LANGUAGE_PROMPT = "Detect the language of the following text and respond with only the language name (English, Korean, Japanese, Chinese, or Unknown):\n\n%s";
    private static final String TRANSLATE_PROMPT = "Translate the following text to %s while preserving the markdown formatting. Keep all markdown syntax (headers, lists, code blocks, bold, italic, links, etc.) intact and only translate the text content. Only output the translated text, no explanations or comments:\n\n%s";

    private final Project project;
    private final Gson gson = new Gson();
    private TranslationCacheService cacheService;

    private Parser markdownParser;
    private HtmlRenderer htmlRenderer;

    public TranslationService(@NotNull Project project) {
        this.project = project;
        this.cacheService = new TranslationCacheService(project);
    }

    public String detectLanguage(String text) throws IOException, InterruptedException {
        String apiKey = TranslationSettings.getInstance(project).getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Gemini API Key not configured. Please set it in Settings > Tools > Translation.");
        }

        String requestBody = buildRequestBody(String.format(DETECT_LANGUAGE_PROMPT, text));
        String url = API_URL + "?key=" + apiKey;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("API request failed with status " + response.statusCode() + ": " + response.body());
        }

        String result = extractText(response.body());
        return normalizeLanguageName(result.trim());
    }

    public String translate(String text) throws IOException, InterruptedException {
        return translate(text, "Korean");
    }

    public String translate(String text, String targetLanguage) throws IOException, InterruptedException {
        return doTranslate(text, targetLanguage, null);
    }

    public String translateToHtml(String text, String targetLanguage, String filePath) throws IOException, InterruptedException {
        String cachedHtml = cacheService.getCache(text, filePath, targetLanguage);
        if (cachedHtml != null) {
            return cachedHtml;
        }

        String translatedText = doTranslate(text, targetLanguage, filePath);
        String htmlContent = toMarkdown(translatedText);

        cacheService.putCache(text, htmlContent, filePath, targetLanguage);

        return htmlContent;
    }

    public @Nullable String getCachedTranslation(String text, String filePath, String targetLanguage) {
        return cacheService.getCacheOnly(text, filePath, targetLanguage);
    }

    private String doTranslate(String text, String targetLanguage, String filePath) throws IOException, InterruptedException {
        String apiKey = TranslationSettings.getInstance(project).getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Gemini API Key not configured. Please set it in Settings > Tools > Translation.");
        }

        String prompt = String.format(TRANSLATE_PROMPT, targetLanguage, text);
        String requestBody = buildRequestBody(prompt);
        String url = API_URL + "?key=" + apiKey;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("API request failed with status " + response.statusCode() + ": " + response.body());
        }

        return extractText(response.body());
    }

    public String toMarkdown(String htmlText) {
        if (markdownParser == null) {
            MutableDataSet options = new MutableDataSet();
            options.set(Parser.EXTENSIONS, Arrays.asList(TablesExtension.create()));
            markdownParser = Parser.builder(options).build();
            htmlRenderer = HtmlRenderer.builder(options).build();
        }
        com.vladsch.flexmark.util.ast.Document document = markdownParser.parse(htmlText);
        return htmlRenderer.render(document);
    }

    private String normalizeLanguageName(String detected) {
        String lower = detected.toLowerCase();
        if (lower.contains("korean") || lower.contains("한국어") || lower.contains("kor")) {
            return "Korean";
        } else if (lower.contains("english") || lower.contains("영어") || lower.contains("eng")) {
            return "English";
        } else if (lower.contains("japanese") || lower.contains("일본어") || lower.contains("日本語") || lower.contains("jpn")) {
            return "Japanese";
        } else if (lower.contains("chinese") || lower.contains("중국어") || lower.contains("中文") || lower.contains("chn")) {
            return "Chinese";
        }
        return "Unknown";
    }

    private String buildRequestBody(String text) {
        JsonObject request = new JsonObject();
        JsonArray contents = new JsonArray();

        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", text);
        parts.add(part);
        content.add("parts", parts);
        contents.add(content);

        request.add("contents", contents);
        return gson.toJson(request);
    }

    private String extractText(String responseBody) {
        try {
            JsonObject response = gson.fromJson(responseBody, JsonObject.class);
            JsonArray candidates = response.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "";
            }

            JsonObject candidate = candidates.get(0).getAsJsonObject();
            JsonObject content = candidate.getAsJsonObject("content");
            JsonArray parts = content.getAsJsonArray("parts");

            if (parts == null || parts.isEmpty()) {
                return "";
            }

            return parts.get(0).getAsJsonObject().get("text").getAsString();
        } catch (Exception e) {
            return "";
        }
    }
}
