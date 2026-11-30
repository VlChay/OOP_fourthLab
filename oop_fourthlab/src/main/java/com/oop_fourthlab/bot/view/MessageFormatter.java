package com.oop_fourthlab.bot.view;

import com.oop_fourthlab.schedule.DayView;
import com.oop_fourthlab.schedule.Lesson;
import com.oop_fourthlab.schedule.NearLesson;
import com.oop_fourthlab.schedule.WeekParity;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

@Component
public class MessageFormatter {

    public static final String BUTTON_NEAR = "Ближайшее занятие";
    public static final String BUTTON_TOMORROW = "На завтра";
    public static final String BUTTON_DAY = "На день";
    public static final String BUTTON_ALL = "На неделю";
    public static final String BUTTON_HELP = "Помощь";
    public static final String BUTTON_CANCEL = "Отмена";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public ReplyKeyboardMarkup mainMenu() {
        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(BUTTON_NEAR);
        firstRow.add(BUTTON_TOMORROW);

        KeyboardRow secondRow = new KeyboardRow();
        secondRow.add(BUTTON_DAY);
        secondRow.add(BUTTON_ALL);

        KeyboardRow thirdRow = new KeyboardRow();
        thirdRow.add(BUTTON_HELP);
        thirdRow.add(BUTTON_CANCEL);

        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(firstRow, secondRow, thirdRow))
                .resizeKeyboard(true)
                .isPersistent(true)
                .inputFieldPlaceholder("Выбери кнопку или введи команду")
                .build();
    }

    public String formatNearLesson(String groupNumber, NearLesson nearLesson) {
        return "Ближайшее занятие для группы " + groupNumber + "\n"
                + DATE.format(nearLesson.date())
                + ",\t" + dayName(nearLesson.day()) + "\n"
                + formatLesson(nearLesson.lesson());
    }

    public String formatDay(String groupNumber, DayView dayView) {
        StringBuilder text = new StringBuilder();
        text.append("Группа ").append(groupNumber).append("\n");
        text.append(dayName(dayView.day()))
                .append(", ")
                .append(dayView.parity().russian())
                .append(" неделя\n");

        if (dayView.lessons().isEmpty()) {
            text.append("Занятий нет.");
        } else {
            for (Lesson lesson : dayView.lessons()) {
                text.append("\n").append(formatLesson(lesson)).append("\n");
            }
        }
        
        return text.toString();
    }

    public String formatWeek(String groupNumber, WeekParity parity, List<DayView> days) {
        StringBuilder text = new StringBuilder();
        text.append("Группа ").append(groupNumber)
                .append(", ").append(parity.russian()).append(" неделя\n");

        for (DayView day : days) {
            text.append("\n                  ").append(dayName(day.day())).append("\n");
            if (day.lessons().isEmpty()) {
                text.append("  Пар нет)67ww\n");
            } else {
                for (Lesson lesson : day.lessons()) {
                    text.append("  ").append(formatLesson(lesson)).append("\n\n");
                }
            }
        }

        return text.toString().trim();
    }

    private String formatLesson(Lesson lesson) {
        StringBuilder text = new StringBuilder();
        text.append("      ")
                .append(lesson.start().format(TIME))
                .append(" – ")
                .append(lesson.end().format(TIME))
                .append("\n")
                .append(lesson.subject())
                .append(" (").append(lesson.type()).append(")");

        if (lesson.room() != null && !lesson.room().isBlank()) {
            text.append("\nауд. ").append(lesson.room());
        }
        if (lesson.teacher() != null && !lesson.teacher().isBlank()) {
            text.append("\n").append(lesson.teacher());
        }

        return text.toString();
    }

    private String dayName(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "Понедельник";
            case TUESDAY -> "Вторник";
            case WEDNESDAY -> "Среда";
            case THURSDAY -> "Четверг";
            case FRIDAY -> "Пятница";
            case SATURDAY -> "Суббота";
            case SUNDAY -> "Воскресенье";
        };
    }
}
