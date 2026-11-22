package com.oop_fourthlab.bot;

import java.util.List;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class ScheduleUpdateConsumer implements LongPollingUpdateConsumer {

    private final UpdateRouter router;

    public ScheduleUpdateConsumer(UpdateRouter router) {
        this.router = router;
    }

    @Override
    public void consume(List<Update> updates) {
        updates.forEach(router::handle);
    }
}
