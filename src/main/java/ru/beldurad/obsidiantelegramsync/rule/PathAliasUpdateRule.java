package ru.beldurad.obsidiantelegramsync.rule;

import com.pengrad.telegrambot.model.Message;
import io.ksilisk.telegrambot.core.handler.update.UpdateHandler;
import io.ksilisk.telegrambot.core.matcher.Matcher;
import io.ksilisk.telegrambot.core.rule.MessageUpdateRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.beldurad.obsidiantelegramsync.handler.PathAliasUpdateHandler;
import ru.beldurad.obsidiantelegramsync.state.StateGroup;
import ru.beldurad.obsidiantelegramsync.state.service.UserStateService;

@Component
@Slf4j
@RequiredArgsConstructor
public class PathAliasUpdateRule implements MessageUpdateRule {

    public final UserStateService userStateService;
    public final PathAliasUpdateHandler handler;

    @Override
    public Matcher<Message> matcher() {
        return m ->
                userStateService
                        .getState(m.from().username()).isInGroup(StateGroup.PATH_CREATE)
                || handler.commands().contains(m.text());
    }

    @Override
    public UpdateHandler handler() {
        return handler;
    }
}
