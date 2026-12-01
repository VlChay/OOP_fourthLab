package com.oop_fourthlab.bot;

import com.oop_fourthlab.bot.command.Command;
import com.oop_fourthlab.bot.view.MessageFormatter;
import com.oop_fourthlab.exception.GroupNotFoundException;
import com.oop_fourthlab.exception.ScheduleUnavailableException;
import com.oop_fourthlab.exception.UserInputException;
import com.oop_fourthlab.ui.ConsoleLogUI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class UpdateRouter {

    private static final int MAX_MESSAGE_LENGTH = 4000;
    private static final Set<String> TYPED_COMMANDS = Set.of(
            "start", "help", "near_lesson", "day", "tomorrow", "all", "cancel"
    );

    private final CommandParser commandParser;
    private final TelegramClient telegramClient;
    private final ConsoleLogUI log;
    private final MessageFormatter formatter;
    private final Map<Long, PendingAction> pendingActions = new ConcurrentHashMap<>();

    public UpdateRouter(
            CommandParser commandParser,
            TelegramClient telegramClient,
            ConsoleLogUI log,
            MessageFormatter formatter
    ) {
        this.commandParser = commandParser;
        this.telegramClient = telegramClient;
        this.log = log;
        this.formatter = formatter;
    }

    public void handle(Update update) {
        if (!update.hasMessage()) {
            return;
        }

        Message message = update.getMessage();
        Long chatId = message.getChatId();

        if (!message.hasText()) {
            send(chatId, "Я понимаю только текст.");
            return;
        }

        String text = message.getText().trim();
        String username = message.getFrom() == null ? "unknown" : message.getFrom().getUserName();
        log.incoming(chatId, username, text);

        if (text.isEmpty()) {
            send(chatId, "Пустое сообщение. Выбери кнопку или напиши /help.");
            return;
        }

        if (isCancel(text)) {
            pendingActions.remove(chatId);
            send(chatId, "Отменил. Выбери кнопку или напиши /help.");
            return;
        }

        if (handleButton(chatId, text)) {
            return;
        }

        if (isTypedCommand(text)) {
            pendingActions.remove(chatId);
        }

        PendingAction pendingAction = pendingActions.remove(chatId);
        String commandText = pendingAction == null ? text : pendingAction.toCommand(text);
        execute(chatId, commandText);
    }

    private boolean handleButton(Long chatId, String text) {
        switch (text) {
            case MessageFormatter.BUTTON_NEAR -> {
                askGroup(chatId, PendingAction.NEAR, "Напиши номер группы, например 5352.");
                return true;
            }
            case MessageFormatter.BUTTON_TOMORROW -> {
                askGroup(chatId, PendingAction.TOMORROW, "Напиши номер группы, например 5352.");
                return true;
            }
            case MessageFormatter.BUTTON_DAY -> {
                askGroup(
                        chatId,
                        PendingAction.DAY,
                        "Напиши день, неделю и группу. Например: monday odd 5352"
                );
                return true;
            }
            case MessageFormatter.BUTTON_ALL -> {
                askGroup(
                        chatId,
                        PendingAction.ALL,
                        "Напиши неделю и группу. Например: odd 5352"
                );
                return true;
            }
            case MessageFormatter.BUTTON_HELP -> {
                execute(chatId, "/help");
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void askGroup(Long chatId, PendingAction action, String prompt) {
        pendingActions.put(chatId, action);
        send(chatId, prompt);
    }

    private boolean isCancel(String text) {
        return "/cancel".equalsIgnoreCase(text) || MessageFormatter.BUTTON_CANCEL.equals(text);
    }

    private boolean isTypedCommand(String text) {
        String command = text.startsWith("/") ? text.substring(1) : text;
        int spaceIndex = command.indexOf(' ');
        if (spaceIndex >= 0) {
            command = command.substring(0, spaceIndex);
        }
        
        return TYPED_COMMANDS.contains(command.toLowerCase(Locale.ROOT));
    }

    private void execute(Long chatId, String text) {
        try {
            Command command = commandParser.parse(text);
            log.command(chatId, command.getClass().getSimpleName());
            sendLong(chatId, command.execute());
        } catch (UserInputException exception) {
            
            send(chatId, exception.getMessage());
        
        } catch (GroupNotFoundException exception) {
         
            send(chatId, "Группа не найдена: " + exception.getMessage());
        
        } catch (ScheduleUnavailableException exception) {
            log.error("Расписание недоступно", exception);
            
            send(chatId, "Расписание сейчас недоступно. Попробуй позже.");
        
        } catch (Exception exception) {
            log.error("Не удалось обработать сообщение", exception);
            
            send(chatId, "Внутренняя ошибка. Попробуй позже.");
        }
    }

    private void sendLong(Long chatId, String text) {
        for (String part : split(text)) {
            send(chatId, part);
        }
    }

    private List<String> split(String text) {
        if (text.length() <= MAX_MESSAGE_LENGTH) {
            return List.of(text);
        }

        List<String> parts = new ArrayList<>();
        int start = 0;

        while (start < text.length()) {
            int end = Math.min(start + MAX_MESSAGE_LENGTH, text.length());
            int newline = text.lastIndexOf('\n', end);
            if (newline > start) {
                end = newline;
            }

            parts.add(text.substring(start, end));
            start = end;

            while (start < text.length() && text.charAt(start) == '\n') {
                start++;
            }
        }

        return parts;
    }

    private void send(Long chatId, String text) {
        try {
            telegramClient
                    .execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(text)
                    .replyMarkup(formatter.mainMenu())
                    .build());
                    
            log.sent(chatId);
        } catch (TelegramApiException exception) {
            log.error("Не удалось отправить сообщение", exception);
        }
    }

    private enum PendingAction {
        NEAR("near_lesson"),
        TOMORROW("tomorrow"),
        DAY("day"),
        ALL("all");

        private final String command;

        PendingAction(String command) {
            this.command = command;
        }

        private String toCommand(String arguments) {
            return command + " " + arguments.trim();
        }
    }
}
