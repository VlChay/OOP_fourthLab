package com.oop_fourthlab.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ConsoleLogUI {

    private static final Logger log = LoggerFactory.getLogger(ConsoleLogUI.class);

    public void incoming(Long chatId, String username, String text) {
        log.info("IN  chat={} user={} text={}", chatId, username, text);
    }

    public void command(Long chatId, String command) {
        log.info("CMD chat={} command={}", chatId, command);
    }

    public void sent(Long chatId) {
        log.info("OUT chat={}", chatId);
    }

    public void error(String message, Throwable exception) {
        log.error(message, exception);
    }
}
