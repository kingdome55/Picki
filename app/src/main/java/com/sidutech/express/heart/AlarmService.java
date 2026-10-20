package com.sidutech.express.heart;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.sidutech.express.AlarmSettingActivity;
import com.sidutech.express.R;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmService extends Service {
    private static final String CHANNEL_ID = "alarm_service_channel";
    private static final int NOTIFICATION_ID = 1001;
    private PowerManager.WakeLock wakeLock;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1001, createNotification());
        PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) getSystemService("power")).newWakeLock(1, "AlarmService::WakeLock");
        this.wakeLock = wakeLockNewWakeLock;
        wakeLockNewWakeLock.acquire();
        Log.d("AlarmService", "服务已启动");
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        setupAllAlarms();
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        PowerManager.WakeLock wakeLock = this.wakeLock;
        if (wakeLock != null && wakeLock.isHeld()) {
            this.wakeLock.release();
        }
        Log.d("AlarmService", "服务已停止");
    }

    private void createNotificationChannel() {
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, "快递提醒服务", 2);
        NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }

    private Notification createNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle("快递提醒服务运行中").setContentText("确保您的快递提醒正常工作").setSmallIcon(R.drawable.receive_alarm).setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) AlarmSettingActivity.class), 201326592)).build();
    }

    private void setupAllAlarms() {
        SharedPreferences sharedPreferences = getSharedPreferences("alarm_settings", 0);
        AlarmManager alarmManager = (AlarmManager) getSystemService(NotificationCompat.CATEGORY_ALARM);
        String[] strArr = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        for (int i = 0; i < 7; i++) {
            String str = strArr[i];
            if (sharedPreferences.getBoolean(str + "_active", false)) {
                AlarmUtils.setAlarmForDay(this, str, sharedPreferences.getInt(str + "_hour", 8), sharedPreferences.getInt(str + "_minute", 0), alarmManager);
            }
        }
    }

    public void setAlarmForDay(String day, int hour, int minute, AlarmManager alarmManager) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(7, getDayOfWeekValue(day));
        calendar.set(11, hour);
        calendar.set(12, minute);
        calendar.set(13, 0);
        calendar.set(14, 0);
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(6, 7);
        }
        Intent intent = new Intent(this, (Class<?>) AlarmReceiver.class);
        intent.putExtra("day", day);
        intent.putExtra("time", String.format("%02d:%02d", Integer.valueOf(hour), Integer.valueOf(minute)));
        alarmManager.setExactAndAllowWhileIdle(0, calendar.getTimeInMillis(), PendingIntent.getBroadcast(this, generateUniqueRequestCode(day, hour, minute), intent, 201326592));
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

    private int generateUniqueRequestCode(String day, int hour, int minute) {
        return (day.hashCode() * 31) + (hour * 60) + minute;
    }
}
