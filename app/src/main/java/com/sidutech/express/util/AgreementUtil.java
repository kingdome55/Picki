package com.sidutech.express.util;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class AgreementUtil {
    private static final String AGREEMENT_ACCEPTED = "agreement_accepted";
    private static final String PREFS_NAME = "app_prefs";

    public static boolean isAgreementAccepted(Context context) {
        if (context == null) {
            return false;
        }
        return context.getSharedPreferences(PREFS_NAME, 0).getBoolean(AGREEMENT_ACCEPTED, false);
    }

    public static void setAgreementAccepted(Context context, boolean accepted) {
        if (context == null) {
            return;
        }
        context.getSharedPreferences(PREFS_NAME, 0).edit().putBoolean(AGREEMENT_ACCEPTED, accepted).apply();
    }

    public static void clearAgreementStatus(Context context) {
        if (context == null) {
            return;
        }
        context.getSharedPreferences(PREFS_NAME, 0).edit().remove(AGREEMENT_ACCEPTED).apply();
    }
}
