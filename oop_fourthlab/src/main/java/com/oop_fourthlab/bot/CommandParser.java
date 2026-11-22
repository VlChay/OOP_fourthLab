package com.oop_fourthlab.bot;

import com.oop_fourthlab.bot.command.AllCommand;
import com.oop_fourthlab.bot.command.Command;
import com.oop_fourthlab.bot.command.DayCommand;
import com.oop_fourthlab.bot.command.HelpCommand;
import com.oop_fourthlab.bot.command.NearLessonCommand;
import com.oop_fourthlab.bot.command.StartCommand;
import com.oop_fourthlab.bot.command.TomorrowCommand;
import com.oop_fourthlab.bot.view.MessageFormatter;
import com.oop_fourthlab.exception.UserInputException;
import com.oop_fourthlab.schedule.WeekParity;
import com.oop_fourthlab.service.ScheduleService;
import com.oop_fourthlab.service.TimeService;
import java.time.DayOfWeek;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class CommandParser {

    private final ScheduleService scheduleService;
    private final TimeService timeService;
    private final MessageFormatter formatter;

    public CommandParser(
            ScheduleService scheduleService,
            TimeService timeService,
            MessageFormatter formatter
    ) {
        this.scheduleService = scheduleService;
        this.timeService = timeService;
        this.formatter = formatter;
    }

    public Command parse(String text) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isBlank()) {
            throw new UserInputException("Пустая команда. Напиши /help.");
        }

        String command = parts[0].toLowerCase(Locale.ROOT);
        if (command.startsWith("/")) {
            command = command.substring(1);
        }

        return switch (command) {
            case "start" -> new StartCommand();
            case "help" -> new HelpCommand();
            case "near_lesson" -> {
                requireArgs(parts, 2, "near_lesson GROUP");
                yield new NearLessonCommand(parts[1], scheduleService, timeService, formatter);
            }
            case "day" -> {
                requireArgs(parts, 4, "DAY WEEK GROUP");
                yield new DayCommand(
                        parts[3],
                        parseDay(parts[1]),
                        parseParity(parts[2]),
                        scheduleService,
                        formatter
                );
            }
            case "tomorrow" -> {
                requireArgs(parts, 2, "tomorrow GROUP");
                yield new TomorrowCommand(parts[1], scheduleService, timeService, formatter);
            }
            case "all" -> {
                requireArgs(parts, 3, "all WEEK GROUP");
                yield new AllCommand(
                        parts[2],
                        parseParity(parts[1]),
                        scheduleService,
                        formatter
                );
            }
            default -> throw new UserInputException(
                    "Неизвестная команда: " + parts[0] + "\n\n" + HelpCommand.TEXT
            );
        };
    }

    private void requireArgs(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new UserInputException("Неверный формат команды.\nИспользование: " + usage);
        }
    }

    private WeekParity parseParity(String value) {
        try {
            return WeekParity.parse(value);
        } catch (IllegalArgumentException exception) {
            throw new UserInputException("Неделя должна быть odd/even или 1/2.");
        }
    }

    private DayOfWeek parseDay(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "monday", "mon", "понедельник", "пн" -> DayOfWeek.MONDAY;
            case "tuesday", "tue", "вторник", "вт" -> DayOfWeek.TUESDAY;
            case "wednesday", "wed", "среда", "ср" -> DayOfWeek.WEDNESDAY;
            case "thursday", "thu", "четверг", "чт" -> DayOfWeek.THURSDAY;
            case "friday", "fri", "пятница", "пт" -> DayOfWeek.FRIDAY;
            case "saturday", "sat", "суббота", "сб" -> DayOfWeek.SATURDAY;
            case "sunday", "sun", "воскресенье", "вс" -> DayOfWeek.SUNDAY;
            default -> throw new UserInputException("Неизвестный день: " + value);
        };
    }
}
