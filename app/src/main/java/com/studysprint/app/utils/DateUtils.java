package com.studysprint.app.utils;

import com.studysprint.app.model.CalendarDay;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Date formatting and weekly calendar strip generation utilities.
 */
public final class DateUtils {
    private DateUtils() {}

    public static String getTodayIso() {
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return isoFormat.format(Calendar.getInstance().getTime());
    }

    public static String getOffsetIso(int offsetDays) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, offsetDays);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    public static String getTodayFormattedFull() {
        Calendar cal = Calendar.getInstance();
        int day = cal.get(Calendar.DAY_OF_MONTH);
        String monthYear = new SimpleDateFormat("MMMM, yyyy", Locale.US).format(cal.getTime());
        return day + getDaySuffix(day) + " " + monthYear;
    }

    public static String getCurrentMonthName() {
        return new SimpleDateFormat("MMMM", Locale.US).format(Calendar.getInstance().getTime());
    }

    public static String getCurrentTimeFormatted() {
        return new SimpleDateFormat("h:mm a", Locale.US).format(Calendar.getInstance().getTime());
    }

    /**
     * Generates a 7-day strip centered on today (3 days prior through 3 days ahead)
     * so today sits prominently near the center of the weekly strip.
     */
    public static List<CalendarDay> buildCurrentWeek() {
        List<CalendarDay> days = new ArrayList<>();
        SimpleDateFormat shortDayFmt = new SimpleDateFormat("EEE", Locale.US);
        SimpleDateFormat dayNumFmt = new SimpleDateFormat("d", Locale.US);
        SimpleDateFormat isoFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM", Locale.US);
        SimpleDateFormat monthYearFmt = new SimpleDateFormat("MMMM, yyyy", Locale.US);

        for (int offset = -3; offset <= 3; offset++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, offset);
            int day = cal.get(Calendar.DAY_OF_MONTH);
            String fullDate = day + getDaySuffix(day) + " " + monthYearFmt.format(cal.getTime());
            days.add(new CalendarDay(
                    shortDayFmt.format(cal.getTime()),
                    dayNumFmt.format(cal.getTime()),
                    isoFmt.format(cal.getTime()),
                    monthFmt.format(cal.getTime()),
                    fullDate,
                    offset == 0
            ));
        }
        return days;
    }

    private static String getDaySuffix(int day) {
        if (day >= 11 && day <= 13) return "th";
        switch (day % 10) {
            case 1: return "st";
            case 2: return "nd";
            case 3: return "rd";
            default: return "th";
        }
    }
}
