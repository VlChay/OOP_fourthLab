package com.oop_fourthlab.bot;

import com.oop_fourthlab.bot.command.Command;
import com.oop_fourthlab.exception.UserInputException;
import com.oop_fourthlab.schedule.GroupNotFoundException;
import com.oop_fourthlab.schedule.ScheduleUnavailableException;
import com.oop_fourthlab.ui.ConsoleLogUI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class UpdateRouter {

    private static final int MAX_MESSAGE_LENGTH = 4000;

    private final CommandParser commandParser;
    private final TelegramClient telegramClient;
    private final ConsoleLogUI log;

    public UpdateRouter(
            CommandParser commandParser,
            TelegramClient telegramClient,
            ConsoleLogUI log
    ) {
        this.commandParser = commandParser;
        this.telegramClient = telegramClient;
        this.log = log;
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

        String text = message.getText();
        String username = message.getFrom() == null ? "unknown" : message.getFrom().getUserName();
        log.incoming(chatId, username, text);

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
            telegramClient.execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(text)
                    .build());
            log.sent(chatId);
        } catch (TelegramApiException exception) {
            log.error("Не удалось отправить сообщение", exception);
        }
    }
}
