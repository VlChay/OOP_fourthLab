package com.oop_fourthlab.bot.command;

import com.oop_fourthlab.bot.view.MessageFormatter;
import com.oop_fourthlab.schedule.DayView;
import com.oop_fourthlab.service.ScheduleService;
import com.oop_fourthlab.service.TimeService;

public class TomorrowCommand implements Command {

    private final String groupNumber;
    private final ScheduleService scheduleService;
    private final TimeService timeService;
    private final MessageFormatter formatter;

    public TomorrowCommand(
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
        DayView dayView = scheduleService.tomorrow(groupNumber, timeService.today());
        return formatter.formatDay(groupNumber, dayView);
    }
}
