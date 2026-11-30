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
            понедельник, вторник, среда, четверг, пятница, суббота, воскресенье
            WEEK: odd / even или 1 / 2
            GROUP: номер группы, например 5352

            Примеры:
            near_lesson 5352
            DAY monday odd 5352
            tomorrow 5352
            all even 5352

            Кнопка «Отмена» сбрасывает текущий выбор.
            """.trim();

    @Override
    public String execute() {
        return TEXT;
    }
}
