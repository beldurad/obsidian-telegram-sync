package ru.beldurad.obsidiantelegramsync.state.service;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.state.UserState;

@Component
public class UserStateService implements StateService<String, UserState> {

    @Override
    @CachePut(key = "#username", value = "state")
    public UserState setState(String username, UserState state) {
        return state;
    }

    @Override
    @Cacheable(key = "#username", value = "state")
    public UserState getState(String username) {
        return UserState.DEFAULT;
    }
}
