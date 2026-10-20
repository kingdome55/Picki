package com.sidutech.express.heart;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmUtils {
    public static void setAlarmForDay(Context context, String day, int hour, int minute, AlarmManager alarmManager) {
        Calendar calendar = Calendar.getInstance();
        int dayOfWeekValue = ((getDayOfWeekValue(day) - calendar.get(7)) + 7) % 7;
        if (dayOfWeekValue == 0) {
            dayOfWeekValue = 7;
        }
        calendar.add(6, dayOfWeekValue);
        calendar.set(11, hour);
        calendar.set(12, minute);
        calendar.set(13, 0);
        calendar.set(14, 0);
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(6, 7);
        }
        Intent intent = new Intent(context, (Class<?>) AlarmReceiver.class);
        intent.putExtra("day", day);
        intent.putExtra("time", String.format("%02d:%02d", Integer.valueOf(hour), Integer.valueOf(minute)));
        alarmManager.setExactAndAllowWhileIdle(0, calendar.getTimeInMillis(), PendingIntent.getBroadcast(context, generateUniqueRequestCode(day, hour, minute), intent, 201326592));
    }

    private static int getDayOfWeekValue(String day) {
        day.hashCode();
        switch (day) {
            case "周三":
                return 4;
            case "周二":
                return 3;
            case "周五":
                return 6;
            case "周六":
                return 7;
            case "周四":
                return 5;
            case "周日":
                return 1;
            default:
                return 2;
        }
    }

    private static int generateUniqueRequestCode(String day, int hour, int minute) {
        return (day.hashCode() * 31) + (hour * 60) + minute;
    }
}
