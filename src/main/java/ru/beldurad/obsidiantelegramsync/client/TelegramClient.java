package ru.beldurad.obsidiantelegramsync.client;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.request.KeyboardButton;
import com.pengrad.telegrambot.model.request.ReplyKeyboardMarkup;
import com.pengrad.telegrambot.request.SendMessage;
import io.ksilisk.telegrambot.core.executor.TelegramBotExecutor;
import io.ksilisk.telegrambot.core.update.Updates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

@Component
@RequiredArgsConstructor
public class TelegramClient {

    private final TelegramBotExecutor executor;

    public void sendTextMessage(Update update, String message) {
        SendMessage sendMessage = new SendMessage(
                Updates.chatId(update),
                message);

        executor.execute(sendMessage);
    }

    public void sendTextMessageWithReplyButtons(Update update, String message, List<String> replyButtons, int buttonsPerRow) {
        Long chatId = Updates.chatId(update);

        SendMessage sendMessage = new SendMessage(chatId, message);

        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup(new KeyboardButton[0]);
        keyboardMarkup.resizeKeyboard(true);
        keyboardMarkup.oneTimeKeyboard(true);
        IntStream
                .range(
                        0,
                        (replyButtons.size() + buttonsPerRow - 1) / buttonsPerRow)
                .mapToObj(i -> replyButtons.subList(
                        i * buttonsPerRow,
                        Math.min((i + 1) * buttonsPerRow, replyButtons.size())
                ))
                .forEach(subList ->
                   keyboardMarkup.addRow(subList.toArray(new String[0]))
                );

        sendMessage.setReplyMarkup(keyboardMarkup);

        executor.execute(sendMessage);
    }
}
