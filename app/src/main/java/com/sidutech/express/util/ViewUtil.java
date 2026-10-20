package com.sidutech.express.util;

import android.app.Activity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

/* JADX INFO: loaded from: classes2.dex */
public class ViewUtil {
    public static void hideOneInputMethod(Activity act, View v) {
        ((InputMethodManager) act.getSystemService("input_method")).hideSoftInputFromWindow(v.getWindowToken(), 0);
    }
}
