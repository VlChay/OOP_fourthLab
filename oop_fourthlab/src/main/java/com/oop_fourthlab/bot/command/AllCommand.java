package com.oop_fourthlab.bot.command;

import com.oop_fourthlab.bot.view.MessageFormatter;
import com.oop_fourthlab.schedule.DayView;
import com.oop_fourthlab.schedule.WeekParity;
import com.oop_fourthlab.service.ScheduleService;
import java.util.List;

public class AllCommand implements Command {

    private final String groupNumber;
    private final WeekParity parity;
    private final ScheduleService scheduleService;
    private final MessageFormatter formatter;

    public AllCommand(
            String groupNumber,
            WeekParity parity,
            ScheduleService scheduleService,
            MessageFormatter formatter
    ) {
        this.groupNumber = groupNumber;
        this.parity = parity;
        this.scheduleService = scheduleService;
        this.formatter = formatter;
    }

    @Override
    public String execute() {
        List<DayView> days = scheduleService.week(groupNumber, parity);
        return formatter.formatWeek(groupNumber, parity, days);
    }
}
