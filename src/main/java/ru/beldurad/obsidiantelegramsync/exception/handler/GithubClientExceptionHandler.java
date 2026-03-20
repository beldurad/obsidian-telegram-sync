package ru.beldurad.obsidiantelegramsync.exception.handler;

import com.pengrad.telegrambot.model.Update;
import io.ksilisk.telegrambot.core.handler.exception.UpdateExceptionHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.client.TelegramClient;
import ru.beldurad.obsidiantelegramsync.exception.GithubClientException;
import ru.beldurad.obsidiantelegramsync.state.UserState;
import ru.beldurad.obsidiantelegramsync.state.service.UserStateService;

@Component
@Slf4j
@RequiredArgsConstructor
public class GithubClientExceptionHandler implements UpdateExceptionHandler {

    private final TelegramClient telegramClient;
    private final UserStateService userStateService;

    @Override
    public boolean supports(Throwable throwable, Update update) {
        return throwable.getClass().equals(GithubClientException.class);
    }

    @Override
    public void handle(Throwable throwable, Update update) {
        log.error(throwable.getMessage());
        telegramClient.sendTextMessage(update, "Ошибка при запросе на Github репозиторий");
        userStateService.setState(update.message().from().username(), UserState.DEFAULT);
    }
}
