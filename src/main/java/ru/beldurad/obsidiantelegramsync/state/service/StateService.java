package ru.beldurad.obsidiantelegramsync.state.service;

public interface StateService<ID, T> {
    T setState(ID id, T state);

    T getState(ID id);
}
