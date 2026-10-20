package com.sidutech.express.util;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes2.dex */
public class SharedUtil {
    private static SharedUtil mUtil;
    private SharedPreferences preferences;

    public static SharedUtil getInstance(Context ctx) {
        if (mUtil == null) {
            SharedUtil sharedUtil = new SharedUtil();
            mUtil = sharedUtil;
            sharedUtil.preferences = ctx.getSharedPreferences("shopping", 0);
        }
        return mUtil;
    }

    public void writeBoolean(String key, boolean value) {
        SharedPreferences.Editor editorEdit = this.preferences.edit();
        editorEdit.putBoolean(key, value);
        editorEdit.commit();
    }

    public boolean readBoolean(String key, boolean defaultValue) {
        return this.preferences.getBoolean(key, defaultValue);
    }
}
