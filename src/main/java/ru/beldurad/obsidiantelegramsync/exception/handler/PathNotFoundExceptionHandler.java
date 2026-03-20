package ru.beldurad.obsidiantelegramsync.exception.handler;

import com.pengrad.telegrambot.model.Update;
import io.ksilisk.telegrambot.core.handler.exception.UpdateExceptionHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.client.TelegramClient;
import ru.beldurad.obsidiantelegramsync.exception.PathNotFoundException;
import ru.beldurad.obsidiantelegramsync.state.UserState;
import ru.beldurad.obsidiantelegramsync.state.service.UserStateService;

@Component
@RequiredArgsConstructor
public class PathNotFoundExceptionHandler implements UpdateExceptionHandler {


    private final TelegramClient telegramClient;
    private final UserStateService userStateService;

    @Override
    public boolean supports(Throwable throwable, Update update) {
        return throwable.getClass().equals(PathNotFoundException.class);
    }

    @Override
    public void handle(Throwable throwable, Update update) {
        telegramClient.sendTextMessage(update, "NOT FOUND");
        userStateService.setState(update.message().from().username(), UserState.DEFAULT);
    }
}