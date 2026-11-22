package com.oop_fourthlab.schedule;

import java.util.Locale;

public enum WeekParity {
    ODD,
    EVEN;

    public static WeekParity parse(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "odd", "1", "нечет", "нечёт", "нечетная", "нечётная" -> ODD;
            case "even", "2", "чет", "чёт", "четная", "чётная" -> EVEN;
            default -> throw new IllegalArgumentException("Неизвестная неделя: " + value);
        };
    }

    public String russian() {
        return this == ODD ? "нечётная" : "чётная";
    }
}
