package com.oop_fourthlab.bot.command;

public class HelpCommand implements Command {

    public static final String TEXT = """
            Доступные команды:

            near_lesson GROUP — ближайшее занятие
            DAY WEEK GROUP — расписание на день
            tomorrow GROUP — расписание на завтра
            all WEEK GROUP — расписание на всю неделю

            DAY: monday, tuesday, wednesday, thursday, friday, saturday, sunday
            WEEK: odd / even или 1 / 2
            GROUP: номер группы, например 4111

            Примеры:
            near_lesson 4111
            DAY monday odd 4111
            tomorrow 4111
            all even 4111
            """.trim();

    @Override
    public String execute() {
        return TEXT;
    }
}
