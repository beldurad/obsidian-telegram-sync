package ru.beldurad.obsidiantelegramsync.state.service;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
public class ContentAdditionStateService implements StateService<String, String> {

    @Override
    @CachePut(key = "#username", value = "pathToAddFile")
    public String setState(String username, String path) {
        return path;
    }

    @Override
    @Cacheable(value = "pathToAddFile")
    public String getState(String username) {
        return null;
    }
}