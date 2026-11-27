package com.oop_fourthlab.bot.command;

public class HelpCommand implements Command {

    public static final String TEXT = """
            Можно пользоваться кнопками снизу или писать команды вручную.

            Команды:

            near_lesson GROUP — ближайшее занятие
            DAY WEEK GROUP — расписание на день
            tomorrow GROUP — расписание на завтра
            all WEEK GROUP — расписание на всю неделю

            DAY: monday, tuesday, wednesday, thursday, friday, saturday, sunday
            WEEK: odd / even или 1 / 2
            GROUP: номер группы, например 5352

            Примеры:
            near_lesson 4111
            DAY monday odd 4111
            tomorrow 4111
            all even 4111

            Кнопка «Отмена» сбрасывает текущий выбор.
            """.trim();

    @Override
    public String execute() {
        return TEXT;
    }
}
