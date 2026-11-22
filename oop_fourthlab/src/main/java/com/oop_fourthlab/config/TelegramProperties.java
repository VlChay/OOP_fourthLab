package com.oop_fourthlab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram")
public record TelegramProperties(String botName, String botToken) {

    public TelegramProperties {
        if (botToken == null || botToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Не задан токен бота. Установи переменную окружения TELEGRAM_BOT_TOKEN."
            );
        }
    }
}
