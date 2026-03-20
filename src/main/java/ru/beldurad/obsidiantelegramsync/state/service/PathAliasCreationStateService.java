package ru.beldurad.obsidiantelegramsync.state.service;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.state.PathAliasAdditionState;

@Component
public class PathAliasCreationStateService implements StateService<String, PathAliasAdditionState> {

    @Override
    @CachePut(key = "#username", value = "pathBuilder")
    public PathAliasAdditionState setState(String username, PathAliasAdditionState path) {
        return path;
    }

    @Override
    @Cacheable(value = "pathBuilder")
    public PathAliasAdditionState getState(String username) {
        return null;
    }
}