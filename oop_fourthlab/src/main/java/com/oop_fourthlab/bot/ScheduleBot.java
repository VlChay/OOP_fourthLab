package com.oop_fourthlab.bot;

import com.oop_fourthlab.config.TelegramProperties;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;

@Component
public class ScheduleBot implements SpringLongPollingBot {

    private final TelegramProperties properties;
    private final ScheduleUpdateConsumer updateConsumer;

    public ScheduleBot(TelegramProperties properties, ScheduleUpdateConsumer updateConsumer) {
        this.properties = properties;
        this.updateConsumer = updateConsumer;
    }

    @Override
    public String getBotToken() {
        return properties.botToken();
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updateConsumer;
    }
}
