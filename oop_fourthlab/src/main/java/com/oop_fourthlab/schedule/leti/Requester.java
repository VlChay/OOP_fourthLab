package com.oop_fourthlab.schedule.leti;

import com.oop_fourthlab.exception.ScheduleUnavailableException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class Requester {

    private static final int TIMEOUT = 10_000;
    private static final String SCHEDULE_URL =
            "https://digital.etu.ru/api/mobile/schedule?weekDay=&groupNumber=%s";
    private static final String SEMESTER_URL =
            "https://digital.etu.ru/api/mobile/semester";

    public String getSchedule(String group) {
        String url = SCHEDULE_URL.formatted(URLEncoder.encode(group, StandardCharsets.UTF_8));
        return get(url);
    }

    public String getSemester() {
        return get(SEMESTER_URL);
    }

    private String get(String url) {
        HttpURLConnection connection = null;

        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setRequestProperty("Accept", "application/json");

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new ScheduleUnavailableException("Сервис вернул HTTP " + code);
            }

            try (InputStream stream = connection.getInputStream()) {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException exception) {
            throw new ScheduleUnavailableException("Не удалось получить данные", exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
