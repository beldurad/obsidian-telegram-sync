package ru.beldurad.obsidiantelegramsync.exception;

public class GithubClientException extends RuntimeException {
    public GithubClientException(String message) {
        super(message);
    }
}
