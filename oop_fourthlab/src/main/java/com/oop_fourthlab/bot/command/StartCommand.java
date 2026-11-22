package com.oop_fourthlab.bot.command;

public class StartCommand implements Command {

    @Override
    public String execute() {
        return """
                Привет! Я бот с расписанием ЛЭТИ.
                Напиши /help, чтобы увидеть список команд.
                """.trim();
    }
}
