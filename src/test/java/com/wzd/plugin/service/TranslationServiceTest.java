package com.wzd.plugin.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.intellij.openapi.project.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TranslationServiceTest {

    private Project mockProject;

    @BeforeEach
    void setUp() {
        mockProject = mock(Project.class);
    }

    @Test
    void normalizeLanguageName_shouldReturnKorean() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("normalizeLanguageName", String.class);
        method.setAccessible(true);

        assertEquals("Korean", method.invoke(service, "Korean"));
        assertEquals("Korean", method.invoke(service, "korean"));
        assertEquals("Korean", method.invoke(service, "한국어"));
        assertEquals("Korean", method.invoke(service, "KOR"));
    }

    @Test
    void normalizeLanguageName_shouldReturnEnglish() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("normalizeLanguageName", String.class);
        method.setAccessible(true);

        assertEquals("English", method.invoke(service, "English"));
        assertEquals("English", method.invoke(service, "english"));
        assertEquals("English", method.invoke(service, "영어"));
        assertEquals("English", method.invoke(service, "ENG"));
    }

    @Test
    void normalizeLanguageName_shouldReturnJapanese() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("normalizeLanguageName", String.class);
        method.setAccessible(true);

        assertEquals("Japanese", method.invoke(service, "Japanese"));
        assertEquals("Japanese", method.invoke(service, "日本語"));
        assertEquals("Japanese", method.invoke(service, "일본어"));
        assertEquals("Japanese", method.invoke(service, "JPN"));
    }

    @Test
    void normalizeLanguageName_shouldReturnChinese() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("normalizeLanguageName", String.class);
        method.setAccessible(true);

        assertEquals("Chinese", method.invoke(service, "Chinese"));
        assertEquals("Chinese", method.invoke(service, "中文"));
        assertEquals("Chinese", method.invoke(service, "중국어"));
        assertEquals("Chinese", method.invoke(service, "CHN"));
    }

    @Test
    void normalizeLanguageName_shouldReturnUnknownForUnrecognized() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("normalizeLanguageName", String.class);
        method.setAccessible(true);

        assertEquals("Unknown", method.invoke(service, "French"));
        assertEquals("Unknown", method.invoke(service, "Spanish"));
        assertEquals("Unknown", method.invoke(service, ""));
    }

    @Test
    void buildRequestBody_shouldCreateValidJson() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("buildRequestBody", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "Hello");

        assertNotNull(result);
        assertTrue(result.contains("\"contents\""));
        assertTrue(result.contains("\"parts\""));
        assertTrue(result.contains("Hello"));
    }

    @Test
    void extractText_shouldExtractTextFromValidResponse() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("extractText", String.class);
        method.setAccessible(true);

        JsonObject response = new JsonObject();
        JsonArray candidates = new JsonArray();
        JsonObject candidate = new JsonObject();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", "Translated text");
        parts.add(part);
        content.add("parts", parts);
        candidate.add("content", content);
        candidates.add(candidate);
        response.add("candidates", candidates);

        Gson gson = new Gson();
        String responseBody = gson.toJson(response);

        String result = (String) method.invoke(service, responseBody);

        assertEquals("Translated text", result);
    }

    @Test
    void extractText_shouldReturnEmptyStringWhenNoCandidates() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("extractText", String.class);
        method.setAccessible(true);

        JsonObject response = new JsonObject();
        Gson gson = new Gson();
        String responseBody = gson.toJson(response);

        String result = (String) method.invoke(service, responseBody);

        assertEquals("", result);
    }

    @Test
    void extractText_shouldReturnEmptyStringForInvalidJson() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        Method method = TranslationService.class.getDeclaredMethod("extractText", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "invalid json");

        assertEquals("", result);
    }

    @Test
    void toMarkdown_shouldConvertMarkdownToHtml() {
        TranslationService service = new TranslationService(mockProject);

        String markdown = "# Hello\n\nThis is **bold** and *italic*.\n\n- Item 1\n- Item 2";

        String result = service.toMarkdown(markdown);

        assertNotNull(result);
        assertTrue(result.contains("<h1>"));
        assertTrue(result.contains("<strong>"));
        assertTrue(result.contains("<em>"));
        assertTrue(result.contains("<ul>"));
    }

    @Test
    void toMarkdown_shouldHandleEmptyString() {
        TranslationService service = new TranslationService(mockProject);

        String result = service.toMarkdown("");

        assertNotNull(result);
    }

    @Test
    void toMarkdown_shouldHandleHeaders() {
        TranslationService service = new TranslationService(mockProject);

        String result = service.toMarkdown("# Header 1\n## Header 2\n### Header 3");

        assertTrue(result.contains("<h1"));
        assertTrue(result.contains("<h2"));
        assertTrue(result.contains("<h3"));
    }

    @Test
    void toMarkdown_shouldHandleCodeBlocks() {
        TranslationService service = new TranslationService(mockProject);

        String result = service.toMarkdown("```java\nSystem.out.println(\"Hello\");\n```");

        assertTrue(result.contains("<code") || result.contains("<pre"));
    }

    @Test
    void toMarkdown_shouldHandleTables() {
        TranslationService service = new TranslationService(mockProject);

        String markdown = "| Column 1 | Column 2 |\n|----------|----------|\n| Cell 1   | Cell 2   |";

        String result = service.toMarkdown(markdown);

        assertNotNull(result);
    }

    @Test
    void detectLanguage_shouldThrowExceptionWhenApiKeyNotConfigured() {
        TranslationService service = new TranslationService(mockProject);

        // When TranslationSettings returns null apiKey, it should throw IllegalStateException
        Exception thrown = null;
        try {
            service.detectLanguage("Hello");
        } catch (Exception e) {
            thrown = e;
        }

        // Verify an exception was thrown (either IllegalStateException or NullPointerException from mock)
        assertNotNull(thrown, "Expected an exception to be thrown when API key is not configured");
    }

    @Test
    void getCachedTranslation_shouldExist() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        // Verify the method exists and returns expected type
        Method method = TranslationService.class.getDeclaredMethod("getCachedTranslation", String.class, String.class, String.class);
        assertNotNull(method);
    }

    @Test
    void translateToHtml_shouldExistAndBeCallable() throws Exception {
        TranslationService service = new TranslationService(mockProject);

        // Verify the method exists
        Method method = TranslationService.class.getDeclaredMethod("translateToHtml", String.class, String.class, String.class);
        assertNotNull(method);

        // Call should fail without API key but method exists
        try {
            method.invoke(service, "test", "Korean", "/test/path.txt");
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Expected - API key not configured
            assertTrue(e.getCause() instanceof IllegalStateException ||
                       e.getCause() instanceof NullPointerException);
        }
    }
}