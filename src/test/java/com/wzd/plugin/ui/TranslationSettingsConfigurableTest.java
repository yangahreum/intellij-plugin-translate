package com.wzd.plugin.ui;

import com.intellij.openapi.project.Project;
import com.wzd.plugin.service.TranslationSettings;
import org.junit.jupiter.api.Test;

import javax.swing.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TranslationSettingsConfigurableTest {

    @Test
    void getDisplayName_shouldReturnTranslation() {
        Project mockProject = mock(Project.class);
        TranslationSettingsConfigurable configurable = new TranslationSettingsConfigurable(mockProject);

        assertEquals("Translation", configurable.getDisplayName());
    }

    @Test
    void isModified_shouldReturnFalseWhenFieldsAreNull() {
        Project mockProject = mock(Project.class);
        TranslationSettingsConfigurable configurable = new TranslationSettingsConfigurable(mockProject);

        // Before createComponent(), fields are null
        assertFalse(configurable.isModified());
    }

    @Test
    void apply_shouldDoNothingWhenFieldsAreNull() {
        Project mockProject = mock(Project.class);
        TranslationSettingsConfigurable configurable = new TranslationSettingsConfigurable(mockProject);

        // Before createComponent(), fields are null - should not throw
        assertDoesNotThrow(() -> configurable.apply());
    }

    @Test
    void reset_shouldDoNothingWhenFieldsAreNull() {
        Project mockProject = mock(Project.class);
        TranslationSettingsConfigurable configurable = new TranslationSettingsConfigurable(mockProject);

        // Before createComponent(), fields are null - should not throw
        assertDoesNotThrow(() -> configurable.reset());
    }
}