package ru.beldurad.obsidiantelegramsync.handler;

import com.pengrad.telegrambot.model.Update;
import io.ksilisk.telegrambot.core.handler.update.command.CommandUpdateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.BotCommands;
import ru.beldurad.obsidiantelegramsync.PathEntityMapper;
import ru.beldurad.obsidiantelegramsync.client.GithubClient;
import ru.beldurad.obsidiantelegramsync.client.TelegramClient;
import ru.beldurad.obsidiantelegramsync.dictionary.PathType;
import ru.beldurad.obsidiantelegramsync.entity.PathEntity;
import ru.beldurad.obsidiantelegramsync.repository.PathEntityRepository;
import ru.beldurad.obsidiantelegramsync.state.PathAliasAdditionState;
import ru.beldurad.obsidiantelegramsync.state.UserState;
import ru.beldurad.obsidiantelegramsync.state.service.PathAliasCreationStateService;
import ru.beldurad.obsidiantelegramsync.state.service.UserStateService;
import ru.beldurad.obsidiantelegramsync.validator.PathValidator;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class PathAliasUpdateHandler implements CommandUpdateHandler {

    private final TelegramClient telegramClient;
    private final UserStateService userStateService;
    private final PathAliasCreationStateService pathAliasCreationStateService;
    private final PathEntityMapper pathEntityMapper;
    private final GithubClient githubClient;
    private final PathEntityRepository pathEntityRepository;

    @Override
    public void handle(Update update) {

        switch (userStateService.getState(update.message().from().username())) {
            case WAIT_PATH -> handlePath(update);
            case WAIT_PATH_ID -> handlePathId(update);
            case WAIT_PATH_TYPE -> handlePathType(update);
            default -> handleDefault(update);
        }
    }

    private void handleDefault(Update update) {
        telegramClient.sendTextMessageWithReplyButtons(
                update,
                "Выберите, путь до файла или до директории вы хотите зафиксировать в системе",
                List.of(
                        "file",
                        "directory"
                ),
                1
        );
        userStateService
                .setState(
                        update.message().from().username(),
                        UserState.WAIT_PATH_TYPE
                );

        PathAliasAdditionState pathState = new PathAliasAdditionState();
        pathState.setOwner(
                update.message().from().username()
        );

        pathAliasCreationStateService.setState(
                update.message().from().username(),
                pathState
        );
    }

    private void handlePathType(Update update) {

        String owner = update.message().from().username();

        PathType type = PathType.valueOf(update.message().text().toUpperCase());

        PathAliasAdditionState pathState = pathAliasCreationStateService.getState(owner);

        pathState.setType(type);

        Map<PathType, String> messageMap = Map.of(
                PathType.FILE, "файла",
                PathType.DIRECTORY, "директории"
        );

        telegramClient.sendTextMessage(
                update,
                String.format("Введите путь до %s", messageMap.get(type))
        );

        userStateService.setState(owner, UserState.WAIT_PATH);
    }

    private void handlePath(Update update) {

        String path = update.message().text().trim();
        String owner = update.message().from().username();
        PathAliasAdditionState pathState = pathAliasCreationStateService.getState(owner);
        if (githubClient.pathExists(path)) {
            PathValidator.validatePath(path);
            pathState.setPath(path);
            telegramClient.sendTextMessage(update, "Введите id пути, который вы хотите сохранить");
            userStateService.setState(update.message().from().username(), UserState.WAIT_PATH_ID);
        } else {
            telegramClient.sendTextMessage(update, "Такого пути не существует");
            userStateService.setState(update.message().from().username(), UserState.DEFAULT);
        }

    }

    private void handlePathId(Update update) {
        String pathId = update.message().text().trim();
        String owner = update.message().from().username();
        PathAliasAdditionState pathState = pathAliasCreationStateService.getState(owner);
        PathValidator.validatePathId(pathId);
        pathState.setPathId(pathId);
        PathEntity entity = pathEntityMapper.toPathEntity(pathState);
        pathEntityRepository.save(entity);
        telegramClient.sendTextMessage(update, "Путь успешно сохранен");
        userStateService.setState(owner, UserState.DEFAULT);
    }


    @Override
    public Set<String> commands() {
        return Set.of(BotCommands.PATH_ADD_COMMAND);
    }
}
