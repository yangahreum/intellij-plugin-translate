package com.wzd.plugin.ui;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.fileChooser.FileChooserDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.TextFieldWithBrowseButton;
import com.intellij.util.ui.JBUI;
import com.wzd.plugin.service.TranslationSettings;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import java.awt.*;

public class TranslationSettingsConfigurable implements Configurable {

    private final Project project;
    private JPanel panel;
    private JPasswordField apiKeyField;
    private TextFieldWithBrowseButton cacheDirectoryField;

    public TranslationSettingsConfigurable(Project project) {
        this.project = project;
    }

    @SuppressWarnings("deprecation")
    private void setupBrowseButton() {
        FileChooserDescriptor descriptor = new FileChooserDescriptor(false, true, false, false, false, true);
        descriptor.setTitle("History 저장경로 선택");
        descriptor.setDescription("번역 히스토리를 저장할 디렉토리를 선택하세요");
        cacheDirectoryField.addBrowseFolderListener(
                "History 저장경로 선택",
                "번역 히스토리를 저장할 디렉토리를 선택하세요",
                project,
                descriptor
        );
    }

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) String getDisplayName() {
        return "Translation";
    }

    @Override
    public @Nullable JComponent createComponent() {
        panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                new EtchedBorder(EtchedBorder.LOWERED),
                new EmptyBorder(12, 12, 12, 12)
        ));

        // API Key Section
        JPanel apiKeySection = createSectionPanel("Gemini API Key", createApiKeyPanel());
        panel.add(apiKeySection);
        panel.add(Box.createVerticalStrut(12));

        // Cache Section
        JPanel cacheSection = createSectionPanel("History 저장경로", createCachePanel());
        panel.add(cacheSection);

        panel.add(Box.createVerticalGlue());

        reset();
        setupBrowseButton();

        return panel;
    }

    private JPanel createSectionPanel(String title, JPanel contentPanel) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 13f));
        titleLabel.setBorder(JBUI.Borders.empty(0, 0, 8, 0));
        section.add(titleLabel);

        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(contentPanel);

        return section;
    }

    private JPanel createApiKeyPanel() {
        JPanel apiKeyPanel = new JPanel();
        apiKeyPanel.setLayout(new BoxLayout(apiKeyPanel, BoxLayout.Y_AXIS));
        apiKeyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        apiKeyField = new JPasswordField(40);
        apiKeyField.setAlignmentX(Component.LEFT_ALIGNMENT);
        apiKeyField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        apiKeyField.setPreferredSize(new Dimension(apiKeyField.getPreferredSize().width, 26));
        apiKeyField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel hint = new JLabel("https://aistudio.google.com/apikey 에서 키를 발급받을 수 있습니다");
        hint.setFont(hint.getFont().deriveFont(hint.getFont().getSize() - 1));
        hint.setForeground(UIManager.getColor("Label.disabledForeground"));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        apiKeyPanel.add(apiKeyField);
        apiKeyPanel.add(hint);

        return apiKeyPanel;
    }

    private JPanel createCachePanel() {
        JPanel cachePanel = new JPanel();
        cachePanel.setLayout(new BoxLayout(cachePanel, BoxLayout.Y_AXIS));
        cachePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        cacheDirectoryField = new TextFieldWithBrowseButton();
        cacheDirectoryField.setAlignmentX(Component.LEFT_ALIGNMENT);
        cacheDirectoryField.getTextField().setColumns(40);
        cacheDirectoryField.getTextField().setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        cacheDirectoryField.setPreferredSize(new Dimension(cacheDirectoryField.getPreferredSize().width, 26));
        cacheDirectoryField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel hint = new JLabel("번역 히스토리를 저장할 경로입니다");
        hint.setFont(hint.getFont().deriveFont(hint.getFont().getSize() - 1));
        hint.setForeground(UIManager.getColor("Label.disabledForeground"));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        cachePanel.add(cacheDirectoryField);
        cachePanel.add(Box.createVerticalStrut(4));
        cachePanel.add(hint);

        return cachePanel;
    }

    @Override
    public boolean isModified() {
        if (apiKeyField == null || cacheDirectoryField == null) {
            return false;
        }
        TranslationSettings settings = TranslationSettings.getInstance(project);
        boolean apiKeyModified = !new String(apiKeyField.getPassword()).equals(settings.getApiKey());
        boolean cacheDirModified = !cacheDirectoryField.getText().equals(settings.getCacheDirectory());
        return apiKeyModified || cacheDirModified;
    }

    @Override
    public void apply() {
        if (apiKeyField == null || cacheDirectoryField == null) {
            return;
        }
        TranslationSettings settings = TranslationSettings.getInstance(project);
        settings.setApiKey(new String(apiKeyField.getPassword()));
        settings.setCacheDirectory(cacheDirectoryField.getText());
    }

    @Override
    public void reset() {
        if (apiKeyField == null || cacheDirectoryField == null) {
            return;
        }
        TranslationSettings settings = TranslationSettings.getInstance(project);
        apiKeyField.setText(settings.getApiKey());
        cacheDirectoryField.setText(settings.getCacheDirectory());
    }
}