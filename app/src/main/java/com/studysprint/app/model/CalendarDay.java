package com.studysprint.app.model;

/**
 * Represents a single day item inside the horizontal weekly calendar strip.
 */
public class CalendarDay {
    private final String dayShort;
    private final String dayNumber;
    private final String dateIso;
    private final String monthYearDisplay;
    private final String fullDateDisplay;
    private final boolean isToday;

    public CalendarDay(String dayShort, String dayNumber, String dateIso,
                       String monthYearDisplay, String fullDateDisplay, boolean isToday) {
        this.dayShort = dayShort;
        this.dayNumber = dayNumber;
        this.dateIso = dateIso;
        this.monthYearDisplay = monthYearDisplay;
        this.fullDateDisplay = fullDateDisplay;
        this.isToday = isToday;
    }

    public String getDayShort() { return dayShort; }
    public String getDayNumber() { return dayNumber; }
    public String getDateIso() { return dateIso; }
    public String getMonthYearDisplay() { return monthYearDisplay; }
    public String getFullDateDisplay() { return fullDateDisplay; }
    public boolean isToday() { return isToday; }
}
