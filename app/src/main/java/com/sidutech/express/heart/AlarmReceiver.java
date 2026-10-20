package com.sidutech.express.heart;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.PowerManager;
import androidx.core.app.NotificationCompat;
import com.sidutech.express.MainActivity;
import com.sidutech.express.R;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.util.OutPutUtil;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "alarm_channel";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) context.getSystemService("power")).newWakeLock(1, "AlarmReceiver::WakeLock");
        wakeLockNewWakeLock.acquire(10000L);
        OutPutUtil.writeLogToFile(context, "测试1");
        int iHasUnreceivedItems = ExpressItemDao.getInstance(context).hasUnreceivedItems();
        OutPutUtil.writeLogToFile(context, "测试2");
        if (iHasUnreceivedItems > 0) {
            OutPutUtil.writeLogToFile(context, "测试3");
            sendNotification(context, iHasUnreceivedItems);
        }
        setNextWeeklyAlarm(context, intent);
        wakeLockNewWakeLock.release();
    }

    private void sendNotification(Context context, int count) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        OutPutUtil.writeLogToFile(context, "测试4");
        notificationManager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, "快递提醒", 4));
        Intent intent = new Intent(context, (Class<?>) MainActivity.class);
        intent.setFlags(268468224);
        notificationManager.notify(1, new NotificationCompat.Builder(context, CHANNEL_ID).setSmallIcon(R.drawable.receive_alarm).setContentTitle("待取件").setContentText("您有" + count + "件未签收的快递，请及时取件！").setPriority(1).setContentIntent(PendingIntent.getActivity(context, 0, intent, 201326592)).setAutoCancel(true).build());
    }

    private void setNextWeeklyAlarm(Context context, Intent originalIntent) {
        String stringExtra = originalIntent.getStringExtra("day");
        if (stringExtra == null) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences("alarm_settings", 0);
        boolean z = sharedPreferences.getBoolean(stringExtra + "_active", false);
        int i = sharedPreferences.getInt(stringExtra + "_hour", 8);
        int i2 = sharedPreferences.getInt(stringExtra + "_minute", 0);
        if (z) {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(NotificationCompat.CATEGORY_ALARM);
            Calendar calendar = Calendar.getInstance();
            calendar.set(7, getDayOfWeekValue(stringExtra));
            calendar.set(11, i);
            calendar.set(12, i2);
            calendar.set(13, 0);
            calendar.add(6, 7);
            Intent intent = new Intent(context, (Class<?>) AlarmReceiver.class);
            intent.putExtra("day", stringExtra);
            alarmManager.setExactAndAllowWhileIdle(0, calendar.getTimeInMillis(), PendingIntent.getBroadcast(context, generateRequestCode(stringExtra, i, i2), intent, 201326592));
        }
    }

    private int getDayOfWeekValue(String day) {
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

    private int generateRequestCode(String day, int hour, int minute) {
        return (day.hashCode() * 31) + (hour * 60) + minute;
    }
}
