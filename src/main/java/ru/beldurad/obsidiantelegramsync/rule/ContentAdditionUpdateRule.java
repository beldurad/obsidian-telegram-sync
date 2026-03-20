package ru.beldurad.obsidiantelegramsync.rule;

import com.pengrad.telegrambot.model.Message;
import io.ksilisk.telegrambot.core.handler.update.UpdateHandler;
import io.ksilisk.telegrambot.core.matcher.Matcher;
import io.ksilisk.telegrambot.core.rule.MessageUpdateRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.handler.ContentAdditionUpdateHandler;
import ru.beldurad.obsidiantelegramsync.state.StateGroup;
import ru.beldurad.obsidiantelegramsync.state.service.UserStateService;

@Component
@RequiredArgsConstructor
public class ContentAdditionUpdateRule implements MessageUpdateRule {

    private final UserStateService userStateService;
    private final ContentAdditionUpdateHandler handler;

    @Override
    public Matcher<Message> matcher() {
        return m ->
                userStateService
                        .getState(m.from().username()).isInGroup(StateGroup.FILE_ADD)
                        ||
                        handler.commands().contains(m.text());
    }

    @Override
    public UpdateHandler handler() {
        return handler;
    }
}

