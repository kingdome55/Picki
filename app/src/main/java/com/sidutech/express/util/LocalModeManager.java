package com.sidutech.express.util;

import android.content.Context;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class LocalModeManager {
    private static final String KEY_LOCAL_MODE = "local_mode";
    private static final String PREFS_NAME = "config";
    private static Context appContext;
    private static final List<OnLocalModeListener> listeners = new ArrayList();

    public interface OnLocalModeListener {
        void onLocalModeBlocked();
    }

    public static void init(Context context) {
        appContext = context.getApplicationContext();
    }

    public static void registerListener(OnLocalModeListener listener) {
        if (listener != null) {
            List<OnLocalModeListener> list = listeners;
            if (list.contains(listener)) {
                return;
            }
            list.add(listener);
        }
    }

    public static void unregisterListener(OnLocalModeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static boolean isLocalMode() {
        Context context = appContext;
        if (context == null) {
            return false;
        }
        return context.getSharedPreferences(PREFS_NAME, 0).getBoolean(KEY_LOCAL_MODE, false);
    }

    public static boolean isLocalMode(Context context) {
        if (context == null) {
            return isLocalMode();
        }
        return context.getSharedPreferences(PREFS_NAME, 0).getBoolean(KEY_LOCAL_MODE, false);
    }

    public static void setLocalMode(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, 0).edit().putBoolean(KEY_LOCAL_MODE, enabled).apply();
    }

    public static boolean checkAndNotify(Context context) {
        if (!isLocalMode(context)) {
            return false;
        }
        Iterator<OnLocalModeListener> it = listeners.iterator();
        while (it.hasNext()) {
            it.next().onLocalModeBlocked();
        }
        return true;
    }

    public static boolean checkAndNotify() {
        if (!isLocalMode()) {
            return false;
        }
        Iterator<OnLocalModeListener> it = listeners.iterator();
        while (it.hasNext()) {
            it.next().onLocalModeBlocked();
        }
        return true;
    }
}
