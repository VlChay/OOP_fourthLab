package com.oop_fourthlab.bot.command;

import com.oop_fourthlab.bot.view.MessageFormatter;
import com.oop_fourthlab.schedule.NearLesson;
import com.oop_fourthlab.service.ScheduleService;
import com.oop_fourthlab.service.TimeService;

public class NearLessonCommand implements Command {

    private final String groupNumber;
    private final ScheduleService scheduleService;
    private final TimeService timeService;
    private final MessageFormatter formatter;

    public NearLessonCommand(
            String groupNumber,
            ScheduleService scheduleService,
            TimeService timeService,
            MessageFormatter formatter
    ) {
        this.groupNumber = groupNumber;
        this.scheduleService = scheduleService;
        this.timeService = timeService;
        this.formatter = formatter;
    }

    @Override
    public String execute() {
        NearLesson nearLesson = scheduleService.nearLesson(groupNumber, timeService.now());
        if (nearLesson == null) {
            return "На ближайшее время занятий не найдено для группы " + groupNumber + ".";
        }
        return formatter.formatNearLesson(groupNumber, nearLesson);
    }
}
