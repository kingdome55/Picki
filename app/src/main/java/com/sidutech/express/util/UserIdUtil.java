package com.sidutech.express.util;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class UserIdUtil {
    public static String getOpenId(Context context) {
        return context.getSharedPreferences("config", 0).getString("openid", "");
    }
}
