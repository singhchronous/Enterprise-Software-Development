package com.academicerp.salary.util;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/** Small helpers for salary months. */
public final class Months {

    public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private Months() {
    }

    /** "November 2026" */
    public static String label(YearMonth month) {
        return month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear();
    }

    public static YearMonth current() {
        return YearMonth.now(ZONE);
    }
}
