package com.sidutech.express.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.enity.UserInfo;
import com.sidutech.express.enmus.MemberType;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class UserInfoUtil {
    private static final String PREF_CONFIG = "config";

    public static UserInfo getCurrentUserInfo(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_CONFIG, 0);
        UserInfo userInfo = new UserInfo();
        userInfo.setLoggedIn(SessionManager.isLogIn(sharedPreferences));
        if (!userInfo.isLoggedIn()) {
            return userInfo;
        }
        userInfo.setOpenId(sharedPreferences.getString("openid", ""));
        userInfo.setNickname(sharedPreferences.getString("nickname", "用户"));
        userInfo.setAvatarUrl(sharedPreferences.getString("avatar_url", ""));
        String string = sharedPreferences.getString("end_date", "");
        if (!TextUtils.isEmpty(string)) {
            try {
                userInfo.setEndDate(EncrUtil.decrypt(string, Constant.secretKey));
            } catch (Exception unused) {
                userInfo.setEndDate("");
            }
        }
        userInfo.setPlanType(sharedPreferences.getString(AccountConstant.play_type, ""));
        userInfo.setMemberExt(sharedPreferences.getString(AccountConstant.ext, ""));
        return userInfo;
    }

    public static boolean isUserLoggedIn(Context context) {
        return SessionManager.isLogIn(context.getSharedPreferences(PREF_CONFIG, 0));
    }

    public static String getUserOpenId(Context context) {
        return context.getSharedPreferences(PREF_CONFIG, 0).getString("openid", "");
    }

    public static String getUserNickname(Context context) {
        return context.getSharedPreferences(PREF_CONFIG, 0).getString("nickname", "用户");
    }

    public static boolean isVipUser(Context context) {
        UserInfo currentUserInfo = getCurrentUserInfo(context);
        if (!currentUserInfo.isLoggedIn()) {
            return false;
        }
        String planType = currentUserInfo.getPlanType();
        return ("travel".equals(planType) || TextUtils.isEmpty(planType)) ? false : true;
    }

    public static boolean isValidVip(Context context) {
        return isVipUser(context) && isEndDateValid(context);
    }

    public static boolean isUltraVipUser(Context context) {
        UserInfo currentUserInfo = getCurrentUserInfo(context);
        if (!currentUserInfo.isLoggedIn()) {
            return false;
        }
        MemberType.ULTRA_FOREVER.getCode();
        MemberType.ULTRA_YEAR.getCode();
        String planType = currentUserInfo.getPlanType();
        return MemberType.ULTRA_FOREVER.getCode().equals(planType) || MemberType.ULTRA_YEAR.getCode().equals(planType) || MemberType.ULTRA_MONTH.getCode().equals(planType);
    }

    public static boolean isValidUltra(Context context) {
        try {
            return isUltraVipUser(context) && isEndDateValid(context);
        } catch (Exception unused) {
            return false;
        }
    }

    public static boolean isPermanentMember(Context context) {
        UserInfo currentUserInfo = getCurrentUserInfo(context);
        if (!currentUserInfo.isLoggedIn()) {
            return false;
        }
        String memberExt = currentUserInfo.getMemberExt();
        return !TextUtils.isEmpty(memberExt) && memberExt.contains(MemberType.FREE_FOREVER.getCode());
    }

    public static boolean isInviteCodeVerified(Context context) {
        UserInfo currentUserInfo = getCurrentUserInfo(context);
        if (!currentUserInfo.isLoggedIn()) {
            return false;
        }
        String memberExt = currentUserInfo.getMemberExt();
        if (TextUtils.isEmpty(memberExt)) {
            return false;
        }
        return memberExt.contains(MemberType.FREE_MONTH.getCode()) || memberExt.contains(MemberType.FREE_FOREVER.getCode());
    }

    public static boolean isEndDateValid(Context context) {
        String strDecrypt;
        String string = context.getSharedPreferences(PREF_CONFIG, 0).getString("end_date", null);
        if (string != null && (strDecrypt = EncrUtil.decrypt(string, Constant.secretKey)) != null && !strDecrypt.isEmpty()) {
            try {
                return new Date().before(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(strDecrypt));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public static int getRemainingDays(Context context) {
        String string = context.getSharedPreferences(PREF_CONFIG, 0).getString("end_date", null);
        if (string != null && !string.isEmpty()) {
            try {
                String strDecrypt = EncrUtil.decrypt(string, Constant.secretKey);
                if (TextUtils.isEmpty(strDecrypt)) {
                    return -1;
                }
                try {
                    return (int) Math.ceil((new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(strDecrypt).getTime() - new Date().getTime()) / 8.64E7d);
                } catch (ParseException e) {
                    e.printStackTrace();
                    return -1;
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return -1;
    }
}
