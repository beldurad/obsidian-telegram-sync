package ru.beldurad.obsidiantelegramsync.handler;

import com.pengrad.telegrambot.model.Update;
import io.ksilisk.telegrambot.core.handler.update.command.CommandUpdateHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.BotCommands;
import ru.beldurad.obsidiantelegramsync.client.GithubClient;
import ru.beldurad.obsidiantelegramsync.client.TelegramClient;
import ru.beldurad.obsidiantelegramsync.dictionary.PathType;
import ru.beldurad.obsidiantelegramsync.entity.PathEntity;
import ru.beldurad.obsidiantelegramsync.exception.PathNotFoundException;
import ru.beldurad.obsidiantelegramsync.repository.PathEntityRepository;
import ru.beldurad.obsidiantelegramsync.state.UserState;
import ru.beldurad.obsidiantelegramsync.state.service.ContentAdditionStateService;
import ru.beldurad.obsidiantelegramsync.state.service.UserStateService;
import ru.beldurad.obsidiantelegramsync.validator.PathValidator;

import java.util.List;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class ContentAdditionUpdateHandler implements CommandUpdateHandler {

    private final UserStateService userStateService;
    private final PathEntityRepository pathEntityRepository;
    private final GithubClient githubClient;
    private final TelegramClient telegramClient;
    private final ContentAdditionStateService contentAdditionStateService;

    @Override
    public void handle(Update update) {

        String username = update.message().from().username();

        switch (userStateService.getState(username)) {
            case WAIT_ADD_PATH_ID -> handlePathId(update);
            case WAIT_ADD_TEXT -> handleText(update);
            case WAIT_FILE_NAME -> handleFilename(update);
            default -> handleDefault(update);
        }
    }

    private void handleFilename(Update update) {
        String username = update.message().from().username();

        String filename = update.message().text();

        PathValidator.validateFilename(filename);

        String path = contentAdditionStateService.getState(username);

        contentAdditionStateService.setState(username, String.format("%s/%s.md", path, filename));

        telegramClient.sendTextMessage(
                update,
                "Введите текст, который вы хотите отправить в репозиторий"
        );

        userStateService.setState(
                username,
                UserState.WAIT_ADD_TEXT
        );

    }

    private void handleDefault(Update update) {

        String username = update.message().from().username();

        List<PathEntity> pathEntities = pathEntityRepository.findAllByOwner(username);

        List<String> paths = pathEntities.stream().map(PathEntity::getPathId).toList();

        telegramClient.sendTextMessageWithReplyButtons(
                update,
                "Выберите путь для сохранения файла:",
                paths,
                2);

        userStateService.setState(
                username,
                UserState.WAIT_ADD_PATH_ID
        );
    }

    private void handlePathId(Update update) {

        String pathId = update.message().text();
        String username = update.message().from().username();


        PathEntity entity = pathEntityRepository
                .findByPathIdAndOwner(pathId, username)
                .orElseThrow(PathNotFoundException::new);

        String path = entity.getPath();


        contentAdditionStateService.setState(username, path);

        if (entity.getType().equals(PathType.DIRECTORY)) {
            telegramClient.sendTextMessage(update, "Введите имя файла без расширений");

            userStateService.setState(username, UserState.WAIT_FILE_NAME);
        } else {
            telegramClient.sendTextMessage(
                    update,
                    "Введите текст, который вы хотите отправить в репозиторий"
            );

            userStateService.setState(
                    username,
                    UserState.WAIT_ADD_TEXT
            );
        }


    }

    private void handleText(Update update) {

        String text = update.message().text();
        String username = update.message().from().username();

        String path = contentAdditionStateService.getState(username);

        log.info("Sending Request");

        githubClient.updateFile(path, text);

        telegramClient.sendTextMessage(update, "Текст успешно добавлен в GitHub");

        userStateService.setState(username, UserState.DEFAULT);
    }

    @Override
    public Set<String> commands() {
        return Set.of(BotCommands.ADD_FILE_COMMAND);
    }
}
