package com.sidutech.express.heart;

import android.app.AlarmManager;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.core.app.NotificationCompat;
import androidx.work.ListenableWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmCheckWorker extends Worker {
    public AlarmCheckWorker(Context context, WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override // androidx.work.Worker
    public ListenableWorker.Result doWork() {
        Context applicationContext = getApplicationContext();
        SharedPreferences sharedPreferences = applicationContext.getSharedPreferences("alarm_settings", 0);
        AlarmManager alarmManager = (AlarmManager) applicationContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
        String[] strArr = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        for (int i = 0; i < 7; i++) {
            String str = strArr[i];
            if (sharedPreferences.getBoolean(str + "_active", false)) {
                AlarmUtils.setAlarmForDay(applicationContext, str, sharedPreferences.getInt(str + "_hour", 8), sharedPreferences.getInt(str + "_minute", 0), alarmManager);
            }
        }
        return ListenableWorker.Result.success();
    }
}
