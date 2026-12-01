package com.oop_fourthlab.bot.command;

import com.oop_fourthlab.bot.view.MessageFormatter;
import com.oop_fourthlab.schedule.DayView;
import com.oop_fourthlab.schedule.WeekParity;
import com.oop_fourthlab.service.ScheduleService;
import java.time.DayOfWeek;

public class DayCommand implements Command {

    private final String groupNumber;
    private final DayOfWeek day;
    private final WeekParity parity;
    private final ScheduleService scheduleService;
    private final MessageFormatter formatter;

    public DayCommand(
            String groupNumber,
            DayOfWeek day,
            WeekParity parity,
            ScheduleService scheduleService,
            MessageFormatter formatter
    ) 
    
    {
        this.groupNumber = groupNumber;
        this.day = day;
        this.parity = parity;
        this.scheduleService = scheduleService;
        this.formatter = formatter;
    }

    @Override
    public String execute() {
        DayView dayView = scheduleService.day(groupNumber, day, parity);
        return formatter.formatDay(groupNumber, dayView);
    }
}
