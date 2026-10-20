package com.sidutech.express.enity;

import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class CalendarDay {
    private final Calendar calendar;
    private final int day;
    private final boolean isCurrentMonth;

    public CalendarDay(int day, boolean isCurrentMonth, Calendar baseCalendar) {
        this.day = day;
        this.isCurrentMonth = isCurrentMonth;
        Calendar calendar = (Calendar) baseCalendar.clone();
        this.calendar = calendar;
        calendar.set(5, day);
    }

    public int getDay() {
        return this.day;
    }

    public boolean isCurrentMonth() {
        return this.isCurrentMonth;
    }

    public Calendar getCalendar() {
        return this.calendar;
    }
}
