package ru.beldurad.obsidiantelegramsync.rule;

import com.pengrad.telegrambot.model.Message;
import io.ksilisk.telegrambot.core.handler.update.UpdateHandler;
import io.ksilisk.telegrambot.core.matcher.Matcher;
import io.ksilisk.telegrambot.core.rule.MessageUpdateRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.handler.StartUpdateHandler;

@Component
@RequiredArgsConstructor
public class StartUpdateRule implements MessageUpdateRule {

    private final StartUpdateHandler handler;

    @Override
    public Matcher<Message> matcher() {
        return m -> handler.commands().contains(m.text());
    }

    @Override
    public UpdateHandler handler() {
        return handler;
    }
}
