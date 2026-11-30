package com.oop_fourthlab.schedule.leti;

import com.oop_fourthlab.exception.ScheduleUnavailableException;
import java.io.IOException;
import java.io.InputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class Requester {
    private static final int TIMEOUT = 10_000;

    private final String urlBody = "https://digital.etu.ru/api/mobile/schedule?weekDay=&groupNumber=%s";
    private final String semesterUrl = "https://digital.etu.ru/api/mobile/semester";

    public String getSchedule(String group) {
        return get(urlBody.formatted(group));
    }

    public String getSemester() {
        return get(semesterUrl);
    }

    private String get(String url) {
        HttpURLConnection connection;

        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                connection.disconnect();
                throw new ScheduleUnavailableException("Сервис вернул HTTP " + code);
            }

            InputStream stream = connection.getInputStream();
            String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            stream.close();
            connection.disconnect();

            return text;
        } catch (IOException exception) {
            throw new ScheduleUnavailableException("Не удалось получить данные", exception);
        }
    }
}
