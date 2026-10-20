package com.sidutech.express.Login;

import android.content.SharedPreferences;
import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class SessionManager {
    private static String LOGIN_FLAG = "isLogIn";

    public static void setLogin(SharedPreferences sharedPreferences, boolean isLoggedIn) {
        Log.i("setLogin", "LoginSave");
        sharedPreferences.edit().putBoolean(LOGIN_FLAG, isLoggedIn).commit();
    }

    public static boolean isLogIn(SharedPreferences sharedPreferences) {
        return sharedPreferences.getBoolean(LOGIN_FLAG, false);
    }
}
