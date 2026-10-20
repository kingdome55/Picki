package com.sidutech.express.util;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/* JADX INFO: loaded from: classes2.dex */
public class SmsPermissionHelper {
    private static final String HUAWEI_SMS_PERMISSION_ACTIVITY = "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity";
    private static final String MIUI_SMS_PERMISSION_ACTIVITY = "com.miui.securitycenter.permission.PermissionTopActivity";
    private static final String OPPO_SMS_PERMISSION_ACTIVITY = "com.coloros.safecenter.permission.startup.StartupAppListActivity";
    private static final String[] REQUIRED_SMS_PERMISSIONS = {"android.permission.READ_SMS", "android.permission.RECEIVE_SMS"};
    private static final String VIVO_SMS_PERMISSION_ACTIVITY = "com.vivo.permissionmanager.activity.StartupAppListActivity";

    public interface PermissionCallback {
        void onAllPermissionsGranted();

        void onPermissionDenied();
    }

    private static boolean checkNotificationPermissionManually(Context context) {
        return true;
    }

    public static void checkNotificationSmsPermission(Activity activity, final PermissionCallback callback) {
        if (isSpecialRom()) {
            showBrandSpecificGuide(activity, callback);
        } else {
            new AlertDialog.Builder(activity).setTitle("权限确认").setMessage("请确保已在系统设置中开启所有短信权限\n\n1. 打开系统设置 → 应用管理\n2. 找到本应用\n3. 开启所有短信相关权限").setPositiveButton("已设置完成", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    callback.onAllPermissionsGranted();
                }
            }).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda4
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    callback.onPermissionDenied();
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showBrandSpecificGuide(final Activity activity, final PermissionCallback callback) {
        Intent intentPutExtra;
        String str;
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        String lowerCase2 = Build.BRAND.toLowerCase();
        if (lowerCase.contains("xiaomi") || lowerCase2.contains("redmi")) {
            intentPutExtra = new Intent().setComponent(new ComponentName("com.miui.securitycenter", MIUI_SMS_PERMISSION_ACTIVITY)).putExtra("extra_permission", "notification_sms");
            str = "小米/红米手机需要额外设置：\n\n1. 打开【设置】\n2. 应用设置\n3. 权限管理\n4. 找到【通知类短信】\n5. 通知类短信开启权限";
        } else if (lowerCase.contains("huawei") || lowerCase2.contains("honor")) {
            intentPutExtra = getFirstAvailableIntent(activity, new Intent[]{new Intent().setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.permissionmanager.ui.MainActivity")), new Intent("android.settings.APPLICATION_DETAILS_SETTINGS").setData(Uri.parse("package:" + activity.getPackageName()))});
            str = "华为/荣耀手机需要额外设置：\n\n1. 打开【设置】\n2. 进入【应用和通知】\n3. 选择【权限管理】\n4. 找到【通知短信】权限\n5. 为本应用开启权限\n\n（如找不到，请尝试在手机管家中设置）";
        } else if (lowerCase.contains("oppo") || lowerCase2.contains("realme") || lowerCase2.contains("oneplus")) {
            intentPutExtra = new Intent().setComponent(new ComponentName("com.coloros.safecenter", OPPO_SMS_PERMISSION_ACTIVITY));
            str = "OPPO/Realme/一加手机需要额外设置：\n\n1. 打开【手机管家】\n2. 进入【权限管理】→【特殊权限】\n3. 选择【通知类短信】\n4. 找到本应用并开启权限";
        } else if (lowerCase.contains("vivo") || lowerCase2.contains("iqoo")) {
            intentPutExtra = new Intent().setComponent(new ComponentName("com.vivo.permissionmanager", VIVO_SMS_PERMISSION_ACTIVITY));
            str = "Vivo/iQOO手机需要额外设置：\n\n1. 打开【i管家】\n2. 进入【应用管理】→【权限管理】\n3. 选择【自启动】和【悬浮窗】权限\n4. 找到本应用并开启权限";
        } else {
            str = "您的手机需要额外设置短信权限：\n\n1. 打开系统设置\n2. 进入应用管理\n3. 找到本应用\n4. 开启所有短信相关权限\n5. 同时开启自启动和后台运行权限";
            intentPutExtra = null;
        }
        Intent resolvedIntent = (intentPutExtra == null || activity.getPackageManager().resolveActivity(intentPutExtra, 0) != null) ? intentPutExtra : null;
        if (resolvedIntent == null) {
            resolvedIntent = createGenericSettingsIntent(activity);
        }
        final Intent intentCreateGenericSettingsIntent = resolvedIntent;
        AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setTitle("特殊权限设置").setMessage(str).setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SmsPermissionHelper.lambda$showBrandSpecificGuide$3(activity, intentCreateGenericSettingsIntent, callback, dialogInterface, i);
            }
        }).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                callback.onPermissionDenied();
            }
        }).create();
        alertDialogCreate.setCancelable(false);
        alertDialogCreate.show();
    }

    static /* synthetic */ void lambda$showBrandSpecificGuide$3(final Activity activity, Intent intent, final PermissionCallback permissionCallback, DialogInterface dialogInterface, int i) {
        try {
            activity.startActivity(intent);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    SmsPermissionHelper.showPermissionConfirmationDialog(activity, permissionCallback);
                }
            }, 2000L);
        } catch (Exception unused) {
            openAppSettings(activity);
            showPermissionConfirmationDialog(activity, permissionCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showPermissionConfirmationDialog(final Activity activity, final PermissionCallback callback) {
        new AlertDialog.Builder(activity).setTitle("权限确认").setMessage("请确认是否已完成所有权限设置：\n\n1. 短信读取权限\n2. 通知类短信权限").setPositiveButton("已完成设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                callback.onAllPermissionsGranted();
            }
        }).setNegativeButton("重新设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SmsPermissionHelper.showBrandSpecificGuide(activity, callback);
            }
        }).setNeutralButton("跳过导入", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                callback.onPermissionDenied();
            }
        }).setCancelable(false).show();
    }

    public static boolean hasAllSmsPermissions(Context context) {
        for (String str : REQUIRED_SMS_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(context, str) != 0) {
                return false;
            }
        }
        return true;
    }

    public static void requestAllSmsPermissions(Activity activity, int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(activity, "android.permission.READ_SMS")) {
            showPermissionRationale(activity, requestCode);
        } else {
            ActivityCompat.requestPermissions(activity, REQUIRED_SMS_PERMISSIONS, requestCode);
        }
    }

    private static void showPermissionRationale(final Activity activity, final int requestCode) {
        new AlertDialog.Builder(activity).setTitle("权限说明").setMessage("我们需要读取短信权限来自动识别快递信息，仅用于提取取件码").setPositiveButton("同意", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ActivityCompat.requestPermissions(activity, SmsPermissionHelper.REQUIRED_SMS_PERMISSIONS, requestCode);
            }
        }).setNegativeButton("拒绝", (DialogInterface.OnClickListener) null).show();
    }

    private static void showBrandSpecificGuide(final Activity activity) {
        Intent intentPutExtra;
        String str;
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        String lowerCase2 = Build.BRAND.toLowerCase();
        if (lowerCase.contains("xiaomi") || lowerCase2.contains("redmi")) {
            intentPutExtra = new Intent().setComponent(new ComponentName("com.miui.securitycenter", MIUI_SMS_PERMISSION_ACTIVITY)).putExtra("extra_permission", "notification_sms");
            str = "小米/红米手机需要额外设置：\n\n1. 打开【设置】\n2. 应用设置\n3. 权限管理\n4. 找到【通知类短信】\n5. 通知类短信开启权限";
        } else if (lowerCase.contains("huawei") || lowerCase2.contains("honor")) {
            intentPutExtra = getFirstAvailableIntent(activity, new Intent[]{new Intent().setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.permissionmanager.ui.MainActivity")), new Intent("android.settings.APPLICATION_DETAILS_SETTINGS").setData(Uri.parse("package:" + activity.getPackageName()))});
            str = "华为/荣耀手机需要额外设置：\n\n1. 打开【设置】\n2. 进入【应用和通知】\n3. 选择【权限管理】\n4. 找到【通知短信】权限\n5. 为本应用开启权限\n\n（如找不到，请尝试在手机管家中设置）";
        } else if (lowerCase.contains("oppo") || lowerCase2.contains("realme") || lowerCase2.contains("oneplus")) {
            intentPutExtra = new Intent().setComponent(new ComponentName("com.coloros.safecenter", OPPO_SMS_PERMISSION_ACTIVITY));
            str = "OPPO/Realme/一加手机需要额外设置：\n\n1. 打开【手机管家】\n2. 进入【权限管理】→【特殊权限】\n3. 选择【通知类短信】\n4. 找到本应用并开启权限";
        } else if (lowerCase.contains("vivo") || lowerCase2.contains("iqoo")) {
            intentPutExtra = new Intent().setComponent(new ComponentName("com.vivo.permissionmanager", VIVO_SMS_PERMISSION_ACTIVITY));
            str = "Vivo/iQOO手机需要额外设置：\n\n1. 打开【i管家】\n2. 进入【应用管理】→【权限管理】\n3. 选择【自启动】和【悬浮窗】权限\n4. 找到本应用并开启权限";
        } else {
            str = "您的手机需要额外设置短信权限：\n\n1. 打开系统设置\n2. 进入应用管理\n3. 找到本应用\n4. 开启所有短信相关权限\n5. 同时开启自启动和后台运行权限";
            intentPutExtra = null;
        }
        Intent resolvedIntent = intentPutExtra;
        if (resolvedIntent != null && activity.getPackageManager().resolveActivity(resolvedIntent, 0) == null) {
            resolvedIntent = null;
        }
        if (resolvedIntent == null) {
            resolvedIntent = createGenericSettingsIntent(activity);
        }
        final Intent finalIntent = resolvedIntent;
        new AlertDialog.Builder(activity).setTitle("特殊权限设置").setMessage(str).setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.util.SmsPermissionHelper$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SmsPermissionHelper.lambda$showBrandSpecificGuide$9(activity, finalIntent, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    static /* synthetic */ void lambda$showBrandSpecificGuide$9(Activity activity, Intent intent, DialogInterface dialogInterface, int i) {
        try {
            activity.startActivity(intent);
        } catch (Exception unused) {
            openAppSettings(activity);
        }
    }

    private static Intent createGenericSettingsIntent(Activity activity) {
        return new Intent("android.settings.APPLICATION_DETAILS_SETTINGS").setData(Uri.parse("package:" + activity.getPackageName()));
    }

    private static Intent getFirstAvailableIntent(Activity activity, Intent[] intents) {
        PackageManager packageManager = activity.getPackageManager();
        for (Intent intent : intents) {
            if (packageManager.resolveActivity(intent, 0) != null) {
                return intent;
            }
        }
        return createGenericSettingsIntent(activity);
    }

    public static void openAppSettings(Activity activity) {
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(intent);
        } catch (Exception unused) {
            activity.startActivity(new Intent("android.settings.APPLICATION_SETTINGS"));
        }
    }

    private static boolean isSpecialRom() {
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        return lowerCase.contains("xiaomi") || lowerCase.contains("huawei") || lowerCase.contains("oppo") || lowerCase.contains("vivo");
    }
}
