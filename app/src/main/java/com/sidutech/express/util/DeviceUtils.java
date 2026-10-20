package com.sidutech.express.util;

import android.os.Build;
import android.text.TextUtils;

/* JADX INFO: loaded from: classes2.dex */
public class DeviceUtils {
    public static boolean isXiaomiDevice() {
        return false;
    }

    private static boolean checkByBrand() {
        String lowerCase = Build.BRAND.toLowerCase();
        return lowerCase.equals("xiaomi") || lowerCase.equals("redmi") || lowerCase.equals("poco");
    }

    private static boolean checkByManufacturer() {
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        return lowerCase.equals("xiaomi") || lowerCase.equals("redmi");
    }

    private static boolean checkByMIUI() {
        try {
            return !TextUtils.isEmpty((String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, "ro.miui.ui.version.name"));
        } catch (Exception unused) {
            return false;
        }
    }
}
