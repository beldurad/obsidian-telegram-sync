package ru.beldurad.obsidiantelegramsync.handler;

import com.pengrad.telegrambot.model.Update;
import io.ksilisk.telegrambot.core.handler.update.command.CommandUpdateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.BotCommands;
import ru.beldurad.obsidiantelegramsync.client.TelegramClient;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class StartUpdateHandler implements CommandUpdateHandler {

    private final TelegramClient telegramClient;

    @Override
    public Set<String> commands() {
        return Set.of(BotCommands.START_COMMAND, BotCommands.MENU_COMMAND);
    }

    @Override
    public void handle(Update update) {
        telegramClient.sendTextMessageWithReplyButtons(update,
                """
                Команды:
                /start /menu - Это сообщение
                /add-path-alias - Добавить новый путь, куда будут складываться новые файлы
                /add-content - Добавить контент к текстовому файлу
                """,
                List.of(
                        BotCommands.START_COMMAND,
                        BotCommands.MENU_COMMAND,
                        BotCommands.PATH_ADD_COMMAND,
                        BotCommands.ADD_FILE_COMMAND), 2);
    }
}
