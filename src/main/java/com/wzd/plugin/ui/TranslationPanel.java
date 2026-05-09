package com.wzd.plugin.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.util.ui.JBUI;
import com.wzd.plugin.service.TranslationHistoryService;
import com.wzd.plugin.service.TranslationService;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;

public class TranslationPanel extends JPanel {

    private final Project project;
    private final TranslationService translationService;
    private final TranslationHistoryService historyService;
    private final JBCefBrowser browser;
    private final JComboBox<String> languageComboBox;
    private final JBLabel statusLabel;
    private final JButton prevButton;
    private final JButton nextButton;
    private final JBLabel historyPositionLabel;
    private final JBLabel fileNameLabel;

    private volatile boolean editorListenerRunning = true;
    private Thread editorListenerThread;

    private boolean isDarkTheme() {
        LookAndFeel lookAndFeel = UIManager.getLookAndFeel();
        if (lookAndFeel != null) {
            String name = lookAndFeel.getName().toLowerCase();
            if (name.contains("dark") || name.contains("darcula")) {
                return true;
            }
        }
        Color bg = UIManager.getColor("Panel.background");
        if (bg != null) {
            double luminance = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255;
            return luminance < 0.5;
        }
        return false;
    }

    private String getBackgroundColor() {
        return isDarkTheme() ? "#1e1e1e" : "#ffffff";
    }

    private String getTextColor() {
        return isDarkTheme() ? "#d4d4d4" : "#333333";
    }

    public TranslationPanel(@NotNull Project project) {
        this.project = project;
        this.translationService = new TranslationService(project);
        this.historyService = new TranslationHistoryService();
        this.browser = new JBCefBrowser();
        this.languageComboBox = new JComboBox<>(new String[]{"Korean", "English", "Japanese", "Chinese"});
        this.languageComboBox.setSelectedItem("Korean");
        this.statusLabel = new JBLabel("Ready");
        this.prevButton = new JButton("<");
        this.nextButton = new JButton(">");
        this.historyPositionLabel = new JBLabel("0 / 0");
        this.fileNameLabel = new JBLabel("");
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(400, 300));
        setMinimumSize(new Dimension(300, 200));
        setupUI();
        loadEditorContentAndDetect();
        registerEditorListener();
    }

    private void registerEditorListener() {
        editorListenerRunning = true;
        editorListenerThread = new Thread(() -> {
            Editor lastEditor = null;
            while (editorListenerRunning) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
                Editor currentEditor = FileEditorManager.getInstance(project).getSelectedTextEditor();
                if (currentEditor != lastEditor) {
                    lastEditor = currentEditor;
                    ApplicationManager.getApplication().invokeLater(() -> loadEditorContentAndDetect());
                }
            }
        }, "TranslationPanel-EditorListener");
        editorListenerThread.setDaemon(true);
        editorListenerThread.start();
    }

    private void loadEditorContentAndDetect() {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        if (editor == null) {
            statusLabel.setText("No editor selected");
            return;
        }

        String selectedText = editor.getSelectionModel().getSelectedText();
        String textToTranslate = (selectedText != null && !selectedText.isEmpty())
                ? selectedText
                : editor.getDocument().getText();

        if (textToTranslate == null || textToTranslate.isBlank()) {
            statusLabel.setText("No text to translate");
            return;
        }

        String filePath = getFilePath(editor);
        String targetLanguage = (String) languageComboBox.getSelectedItem();

        statusLabel.setText("Checking cache...");

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            // Check cache first
            String cachedHtml = translationService.getCachedTranslation(textToTranslate, filePath, targetLanguage);
            if (cachedHtml != null) {
                historyService.add(textToTranslate, cachedHtml, filePath, targetLanguage, true);
                ApplicationManager.getApplication().invokeLater(() -> {
                    displayTranslation(cachedHtml);
                    fileNameLabel.setText(getRelativePath(filePath));
                    updateHistoryUI();
                    statusLabel.setText("Loaded from cache");
                });
                return;
            }

            // No cache, detect language only (don't translate)
            statusLabel.setText("Detecting language...");
            try {
                translationService.detectLanguage(textToTranslate);
                ApplicationManager.getApplication().invokeLater(() -> {
                    statusLabel.setText("Ready");
                });
            } catch (Exception e) {
                ApplicationManager.getApplication().invokeLater(() -> {
                    statusLabel.setText("Detection failed: " + e.getMessage());
                });
            }
        });
    }

    private void setupUI() {
        // Top panel with two rows: file/navigation and target language
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        topPanel.setMinimumSize(new Dimension(0, 50));

        // Row 1: File name + Navigation (< >) + Position (1/1)
        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setBorder(JBUI.Borders.empty(4, 6));

        JPanel navButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        prevButton.setEnabled(false);
        nextButton.setEnabled(false);
        prevButton.setPreferredSize(new Dimension(30, 24));
        nextButton.setPreferredSize(new Dimension(30, 24));
        prevButton.addActionListener(e -> navigateHistory(-1));
        nextButton.addActionListener(e -> navigateHistory(1));
        navButtonsPanel.add(prevButton);
        navButtonsPanel.add(nextButton);

        historyPositionLabel.setBorder(JBUI.Borders.empty(0, 10, 0, 0));
        navButtonsPanel.add(historyPositionLabel);

        fileNameLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        row1.add(fileNameLabel, BorderLayout.WEST);
        row1.add(navButtonsPanel, BorderLayout.CENTER);
        row1.add(historyPositionLabel, BorderLayout.EAST);

        // Row 2: Target language selector + Translate button
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JBLabel targetLabel = new JBLabel("Target:");
        targetLabel.setBorder(JBUI.Borders.empty(0, 10, 0, 0));
        row2.add(targetLabel);
        row2.add(languageComboBox);

        JButton translateButton = new JButton("Translate");
        translateButton.addActionListener(e -> performTranslation());
        row2.add(Box.createHorizontalStrut(10));
        row2.add(translateButton);

        topPanel.add(row1);
        topPanel.add(row2);

        add(topPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JBScrollPane(browser.getComponent());
        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setBorder(JBUI.Borders.empty(3, 6));
        statusLabel.setForeground(UIManager.getColor("Label.disabledForeground"));
        add(statusLabel, BorderLayout.SOUTH);

        // Display initial empty state message
        displayInitialMessage();
    }

    private void displayInitialMessage() {
        String initialHtml = buildStyledHtml("""
            <div style="text-align: center; padding: 40px 20px; color: #888;">
                <div style="font-size: 16px; margin-bottom: 10px;">Translation Panel</div>
                <div style="font-size: 13px;">Select text in editor and click Translate,<br/>or open a file to get started.</div>
            </div>
            """);
        browser.loadHTML(initialHtml);
    }

    private void navigateHistory(int direction) {
        TranslationHistoryService.TranslationHistoryRecord record;
        if (direction < 0) {
            record = historyService.previous();
        } else {
            record = historyService.next();
        }

        if (record != null) {
            displayTranslation(record.translatedHtml);
            fileNameLabel.setText(getRelativePath(record.filePath));
            updateHistoryUI();
        }
    }

    private void displayTranslation(String htmlContent) {
        String styledHtml = buildStyledHtml(htmlContent);
        browser.loadHTML(styledHtml);
    }

    private void updateHistoryUI() {
        prevButton.setEnabled(historyService.hasPrevious());
        nextButton.setEnabled(historyService.hasNext());
        historyPositionLabel.setText(historyService.getCurrentPosition() + " / " + historyService.getTotalCount());
    }

    private void performTranslation() {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        if (editor == null) {
            statusLabel.setText("No editor selected");
            return;
        }

        String selectedText = editor.getSelectionModel().getSelectedText();
        String textToTranslate = (selectedText != null && !selectedText.isEmpty())
                ? selectedText
                : editor.getDocument().getText();

        if (textToTranslate == null || textToTranslate.isBlank()) {
            statusLabel.setText("No text to translate");
            return;
        }

        String apiKey = com.wzd.plugin.service.TranslationSettings.getInstance(project).getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            Messages.showInfoMessage(project, "Please configure API Key in Settings > Tools > Translation.", "API Key Required");
            return;
        }

        String targetLanguage = (String) languageComboBox.getSelectedItem();
        boolean isMarkdown = isMarkdownFile(editor);
        statusLabel.setText("Translating...");

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                String filePath = getFilePath(editor);
                String fileName = getFileName(editor);
                String htmlContent;
                boolean fromCache = false;

                // First check if cached translation exists
                String cachedHtml = translationService.getCachedTranslation(textToTranslate, filePath, targetLanguage);
                if (cachedHtml != null) {
                    htmlContent = cachedHtml;
                    fromCache = true;
                } else {
                    htmlContent = translationService.translateToHtml(textToTranslate, targetLanguage, filePath);
                }

                historyService.add(textToTranslate, htmlContent, filePath, targetLanguage, fromCache);

                final boolean cached = fromCache;
                ApplicationManager.getApplication().invokeLater(() -> {
                    displayTranslation(htmlContent);
                    fileNameLabel.setText(getRelativePath(filePath));
                    updateHistoryUI();
                    statusLabel.setText(cached ? "Loaded from cache" : "Translation complete");
                });
            } catch (Exception e) {
                ApplicationManager.getApplication().invokeLater(() -> {
                    statusLabel.setText("Error: " + e.getMessage());
                });
            }
        });
    }

    private String getFileName(Editor editor) {
        VirtualFile virtualFile = FileDocumentManager.getInstance().getFile(editor.getDocument());
        return virtualFile != null ? virtualFile.getName() : "";
    }

    private String getFilePath(Editor editor) {
        VirtualFile virtualFile = FileDocumentManager.getInstance().getFile(editor.getDocument());
        return virtualFile != null ? virtualFile.getPath() : "";
    }

    private String getRelativePath(String absolutePath) {
        if (absolutePath == null || absolutePath.isEmpty()) {
            return "";
        }
        int srcIndex = absolutePath.indexOf("/src/");
        if (srcIndex > 0) {
            return absolutePath.substring(srcIndex + 1);
        }
        return absolutePath;
    }

    private String buildStyledHtml(String content) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body {
                        background-color: %s;
                        color: %s;
                        padding: 12px;
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                        font-size: 14px;
                        line-height: 1.5;
                        margin: 0;
                    }
                    pre, code {
                        background-color: %s;
                        color: %s;
                        padding: 2px 6px;
                        border-radius: 3px;
                        font-family: 'JetBrains Mono', 'Fira Code', monospace;
                    }
                    pre {
                        padding: 10px;
                        overflow-x: auto;
                    }
                </style>
            </head>
            <body>%s</body>
            </html>
            """,
                getBackgroundColor(), getTextColor(),
                isDarkTheme() ? "#2d2d2d" : "#f5f5f5",
                isDarkTheme() ? "#ce9178" : "#a855f7",
                content);
    }

    private boolean isMarkdownFile(Editor editor) {
        VirtualFile virtualFile = FileDocumentManager.getInstance().getFile(editor.getDocument());
        return virtualFile != null && virtualFile.getName().endsWith(".md");
    }

    @Override
    public void removeNotify() {
        editorListenerRunning = false;
        if (editorListenerThread != null) {
            editorListenerThread.interrupt();
        }
        super.removeNotify();
    }
}