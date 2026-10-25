package com.sidutech.express.util;

import android.content.Context;
import android.util.Log;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/* JADX INFO: loaded from: classes2.dex */
public class VipUtil {
    public static boolean isVipExpired(Context context) {
        // 会员体系已关闭：不再判定过期（小组件全部风格免费可用）
        if (true) {
            return false;
        }
        String string = context.getSharedPreferences("config", 0).getString("end_date", null);
        if (string == null) {
            return true;
        }
        try {
            return LocalDateTime.parse(EncrUtil.decrypt(string, Constant.secretKey), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).isBefore(LocalDateTime.now());
        } catch (Exception e) {
            Log.e("VIPCheck", "会员状态检查失败", e);
            return true;
        }
    }

    public static String getVipExpiryDate(Context context) {
        String string = context.getSharedPreferences("config", 0).getString("end_date", null);
        if (string == null) {
            return "未开通会员";
        }
        try {
            return EncrUtil.decrypt(string, Constant.secretKey).replace(" ", "  ");
        } catch (Exception e) {
            Log.e("VIPCheck", "获取会员到期时间失败", e);
            return "解析失败";
        }
    }

    public static boolean hasVipInfo(Context context) {
        return context.getSharedPreferences("config", 0).getString("end_date", null) != null;
    }

    public static String getPlanType(Context context) {
        return context.getSharedPreferences("config", 0).getString(AccountConstant.play_type, "");
    }
}
