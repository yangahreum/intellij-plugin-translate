package com.wzd.plugin.service;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Service(Service.Level.PROJECT)
@State(name = "TranslationSettings", storages = @Storage("translationSettings.xml"))
public final class TranslationSettings implements PersistentStateComponent<TranslationSettings.State> {

    private State state = new State();

    public static TranslationSettings getInstance(@NotNull Project project) {
        return project.getService(TranslationSettings.class);
    }

    @Override
    public @Nullable State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }

    public String getApiKey() {
        return state.apiKey;
    }

    public void setApiKey(String apiKey) {
        state.apiKey = apiKey;
    }

    public String getCacheDirectory() {
        return state.cacheDirectory;
    }

    public void setCacheDirectory(String cacheDirectory) {
        state.cacheDirectory = cacheDirectory;
    }

    public static class State {
        public String apiKey = "";
        public String cacheDirectory = ".cache";
    }
}
