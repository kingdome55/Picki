package com.sidutech.express;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.adapter.DaySettingAdapter;
import com.sidutech.express.enity.DaySetting;
import com.sidutech.express.heart.AlarmReceiver;
import com.sidutech.express.heart.AlarmService;
import com.sidutech.express.util.OutPutUtil;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmSettingActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_ALARM_PERMISSION = 100;
    private static final int REQUEST_CODE_EXACT_ALARM = 100;
    private static final int REQUEST_CODE_NOTIFICATION_PERMISSION = 101;
    private DaySettingAdapter adapter;
    private AlarmManager alarmManager;
    private List<DaySetting> daySettings;
    private RecyclerView rvAlarmSettings;
    private SharedPreferences sharedPreferences;

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS") == 0) {
            return;
        }
        ActivityCompat.requestPermissions(this, new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm_setting);
        this.alarmManager = (AlarmManager) getSystemService(NotificationCompat.CATEGORY_ALARM);
        requestNotificationPermission();
        checkBatteryOptimization(new Runnable() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AlarmSettingActivity.this.m123lambda$onCreate$0$comsidutechexpressAlarmSettingActivity();
            }
        });
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.rv_alarm_settings);
        this.rvAlarmSettings = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.sharedPreferences = getSharedPreferences("alarm_settings", 0);
        initializeData();
        DaySettingAdapter daySettingAdapter = new DaySettingAdapter(this.daySettings, this, new DaySettingAdapter.OnTimeClickListener() { // from class: com.sidutech.express.AlarmSettingActivity.1
            @Override // com.sidutech.express.adapter.DaySettingAdapter.OnTimeClickListener
            public void onTimeClick(DaySetting setting, int position) {
                AlarmSettingActivity.this.showTimePickerDialog(setting, position);
            }
        });
        this.adapter = daySettingAdapter;
        this.rvAlarmSettings.setAdapter(daySettingAdapter);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AlarmSettingActivity.this.m124lambda$onCreate$1$comsidutechexpressAlarmSettingActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-AlarmSettingActivity, reason: not valid java name */
    /* synthetic */ void m124lambda$onCreate$1$comsidutechexpressAlarmSettingActivity(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTimePickerDialog(final DaySetting setting, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.IOSDialogTheme);
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_time_picker, (ViewGroup) null);
        builder.setView(viewInflate);
        final EditText editText = (EditText) viewInflate.findViewById(R.id.et_hour);
        final EditText editText2 = (EditText) viewInflate.findViewById(R.id.et_minute);
        Button button = (Button) viewInflate.findViewById(R.id.btn_cancel);
        Button button2 = (Button) viewInflate.findViewById(R.id.btn_confirm);
        editText.setText(String.valueOf(setting.getHour()));
        editText2.setText(String.valueOf(setting.getMinute()));
        final AlertDialog alertDialogCreate = builder.create();
        if (alertDialogCreate.getWindow() != null) {
            alertDialogCreate.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                alertDialogCreate.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AlarmSettingActivity.this.m125lambda$showTimePickerDialog$3$comsidutechexpressAlarmSettingActivity(editText, editText2, setting, position, alertDialogCreate, view);
            }
        });
        alertDialogCreate.show();
    }

    /* JADX INFO: renamed from: lambda$showTimePickerDialog$3$com-sidutech-express-AlarmSettingActivity, reason: not valid java name */
    /* synthetic */ void m125lambda$showTimePickerDialog$3$comsidutechexpressAlarmSettingActivity(EditText editText, EditText editText2, DaySetting daySetting, int i, AlertDialog alertDialog, View view) {
        try {
            int i2 = Integer.parseInt(editText.getText().toString());
            int i3 = Integer.parseInt(editText2.getText().toString());
            if (i2 >= 0 && i2 <= 23 && i3 >= 0 && i3 <= 59) {
                daySetting.setHour(i2);
                daySetting.setMinute(i3);
                this.adapter.notifyItemChanged(i);
                saveSettings();
                alertDialog.dismiss();
                return;
            }
            Toast.makeText(this, "请输入有效的时间", 0).show();
        } catch (NumberFormatException unused) {
            Toast.makeText(this, "请输入有效的时间", 0).show();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && Build.VERSION.SDK_INT >= 31) {
            if (((AlarmManager) getSystemService(NotificationCompat.CATEGORY_ALARM)).canScheduleExactAlarms()) {
                Toast.makeText(this, "精确闹钟权限已授予", 0).show();
            } else {
                Toast.makeText(this, "精确闹钟权限被拒绝", 0).show();
            }
        }
        if (requestCode == 100) {
            saveSettings();
        }
    }

    private void initializeData() {
        this.daySettings = new ArrayList();
        String[] strArr = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        for (int i = 0; i < 7; i++) {
            String str = strArr[i];
            this.daySettings.add(new DaySetting(str, this.sharedPreferences.getBoolean(str + "_active", false), this.sharedPreferences.getInt(str + "_hour", 8), this.sharedPreferences.getInt(str + "_minute", 0)));
        }
    }

    public void saveSettings() {
        SharedPreferences.Editor editorEdit = this.sharedPreferences.edit();
        AlarmManager alarmManager = (AlarmManager) getSystemService(NotificationCompat.CATEGORY_ALARM);
        Iterator<DaySetting> it = this.daySettings.iterator();
        while (it.hasNext()) {
            cancelExistingAlarm(it.next().getDayOfWeek(), alarmManager);
        }
        for (DaySetting daySetting : this.daySettings) {
            String dayOfWeek = daySetting.getDayOfWeek();
            editorEdit.putBoolean(dayOfWeek + "_active", daySetting.isActive());
            editorEdit.putInt(dayOfWeek + "_hour", daySetting.getHour());
            editorEdit.putInt(dayOfWeek + "_minute", daySetting.getMinute());
            if (daySetting.isActive()) {
                setAlarmForDay(daySetting, alarmManager);
            }
        }
        editorEdit.apply();
        startAlarmService();
    }

    private void startAlarmService() {
        startForegroundService(new Intent(this, (Class<?>) AlarmService.class));
    }

    private void setAlarmForDay(DaySetting setting, AlarmManager alarmManager) {
        Calendar calendar = Calendar.getInstance();
        int dayOfWeekValue = getDayOfWeekValue(setting.getDayOfWeek());
        int i = 7;
        int i2 = calendar.get(7);
        int i3 = calendar.get(11);
        int i4 = calendar.get(12);
        int i5 = dayOfWeekValue - i2;
        if (i5 < 0) {
            i5 += 7;
        }
        if (i5 != 0 || (setting.getHour() >= i3 && (setting.getHour() != i3 || setting.getMinute() > i4))) {
            i = i5;
        }
        calendar.add(6, i);
        calendar.set(11, setting.getHour());
        calendar.set(12, setting.getMinute());
        calendar.set(13, 0);
        calendar.set(14, 0);
        Intent intent = new Intent(this, (Class<?>) AlarmReceiver.class);
        intent.putExtra("day", setting.getDayOfWeek());
        intent.putExtra("time", setting.getFormattedTime());
        PendingIntent broadcast = PendingIntent.getBroadcast(this, generateUniqueRequestCode(setting), intent, 201326592);
        long timeInMillis = calendar.getTimeInMillis();
        alarmManager.setExactAndAllowWhileIdle(0, timeInMillis, broadcast);
        OutPutUtil.writeLogToFile(this, "设置精确闹钟 - " + setting.getDayOfWeek() + " " + String.format("%02d:%02d", Integer.valueOf(setting.getHour()), Integer.valueOf(setting.getMinute())) + " | 触发时间: " + new Date(timeInMillis) + " | 延迟: " + ((timeInMillis - System.currentTimeMillis()) / 60000) + "分钟");
    }

    private int generateUniqueRequestCode(DaySetting setting) {
        return (setting.getDayOfWeek().hashCode() * 31) + (setting.getHour() * 60) + setting.getMinute();
    }

    private void cancelExistingAlarm(String day, AlarmManager alarmManager) {
        alarmManager.cancel(PendingIntent.getBroadcast(this, generateUniqueRequestCode(new DaySetting(day, false, this.sharedPreferences.getInt(day + "_hour", 0), this.sharedPreferences.getInt(day + "_minute", 0))), new Intent(this, (Class<?>) AlarmReceiver.class), 201326592));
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

    private void checkBatteryOptimization(final Runnable nextStep) {
        // 改为页内说明条提示，不再每次进入弹窗打断
        if (true) {
            if (nextStep != null) {
                nextStep.run();
            }
            return;
        }
        if (((PowerManager) getSystemService("power")).isIgnoringBatteryOptimizations(getPackageName())) {
            if (nextStep != null) {
                nextStep.run();
            }
        } else {
            AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setTitle("电池优化设置").setMessage("为保障快递提醒正常工作，请允许应用忽略电池优化").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    AlarmSettingActivity.this.m121lambda$checkBatteryOptimization$4$comsidutechexpressAlarmSettingActivity(dialogInterface, i);
                }
            }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).create();
            alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda4
                @Override // android.content.DialogInterface.OnDismissListener
                public final void onDismiss(DialogInterface dialogInterface) {
                    AlarmSettingActivity.lambda$checkBatteryOptimization$5(nextStep, dialogInterface);
                }
            });
            alertDialogCreate.show();
        }
    }

    /* JADX INFO: renamed from: lambda$checkBatteryOptimization$4$com-sidutech-express-AlarmSettingActivity, reason: not valid java name */
    /* synthetic */ void m121lambda$checkBatteryOptimization$4$comsidutechexpressAlarmSettingActivity(DialogInterface dialogInterface, int i) {
        try {
            Intent intent = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
        }
    }

    static /* synthetic */ void lambda$checkBatteryOptimization$5(Runnable runnable, DialogInterface dialogInterface) {
        if (runnable != null) {
            runnable.run();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: checkExactAlarmPermission, reason: merged with bridge method [inline-methods] */
    public void m123lambda$onCreate$0$comsidutechexpressAlarmSettingActivity() {
        if (Build.VERSION.SDK_INT >= 31) {
            if (this.alarmManager == null) {
                this.alarmManager = (AlarmManager) getSystemService(NotificationCompat.CATEGORY_ALARM);
            }
            if (this.alarmManager.canScheduleExactAlarms()) {
                return;
            }
            new AlertDialog.Builder(this).setTitle("需要精确闹钟权限").setMessage("请允许使用精确闹钟功能，以确保快递提醒准时送达").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.AlarmSettingActivity$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    AlarmSettingActivity.this.m122lambda$checkExactAlarmPermission$6$comsidutechexpressAlarmSettingActivity(dialogInterface, i);
                }
            }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: renamed from: lambda$checkExactAlarmPermission$6$com-sidutech-express-AlarmSettingActivity, reason: not valid java name */
    /* synthetic */ void m122lambda$checkExactAlarmPermission$6$comsidutechexpressAlarmSettingActivity(DialogInterface dialogInterface, int i) {
        requestExactAlarmPermission();
    }

    private void requestExactAlarmPermission() {
        try {
            Intent intent = new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM");
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 100);
        } catch (Exception unused) {
            Toast.makeText(this, "无法打开系统设置，请手动开启权限", 0).show();
            Intent intent2 = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent2.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent2);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        m123lambda$onCreate$0$comsidutechexpressAlarmSettingActivity();
    }
}
