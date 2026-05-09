package com.wzd.plugin.ui;

import com.intellij.openapi.project.Project;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TranslationToolWindowFactoryTest {

    @Test
    void constructor_shouldCreateInstance() {
        TranslationToolWindowFactory factory = new TranslationToolWindowFactory();
        assertNotNull(factory);
    }
}