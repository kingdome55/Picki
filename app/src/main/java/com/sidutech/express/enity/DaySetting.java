package com.sidutech.express.enity;

import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class DaySetting {
    private boolean active;
    private String dayOfWeek;
    private int hour;
    private int minute;

    public DaySetting(String dayOfWeek, boolean active, int hour, int minute) {
        this.dayOfWeek = dayOfWeek;
        this.active = active;
        this.hour = hour;
        this.minute = minute;
    }

    public String getDayOfWeek() {
        return this.dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getHour() {
        return this.hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return this.minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public String getFormattedTime() {
        return String.format(Locale.getDefault(), "%02d:%02d", Integer.valueOf(this.hour), Integer.valueOf(this.minute));
    }
}
