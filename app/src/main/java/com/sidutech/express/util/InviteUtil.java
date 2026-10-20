package com.sidutech.express.util;

import androidx.exifinterface.media.ExifInterface;
import java.security.MessageDigest;
import java.util.Base64;

/* JADX INFO: loaded from: classes2.dex */
public class InviteUtil {
    public static String generateInviteCode(String userId) {
        try {
            return Base64.getEncoder().encodeToString(MessageDigest.getInstance("MD5").digest(("KUAIDI" + userId).getBytes())).substring(0, 8).replaceAll("[^A-Z0-9]", ExifInterface.GPS_MEASUREMENT_IN_PROGRESS);
        } catch (Exception unused) {
            return "KD" + String.format("%06d", userId);
        }
    }

    public static boolean isValidInviteCode(String code) {
        if (code == null || code.length() < 6 || code.length() > 10 || !code.matches("^[A-Z0-9]+$")) {
            return false;
        }
        String[] strArr = {"ADMIN", "SYSTEM", "ROOT", "NULL"};
        for (int i = 0; i < 4; i++) {
            if (code.contains(strArr[i])) {
                return false;
            }
        }
        return true;
    }
}
