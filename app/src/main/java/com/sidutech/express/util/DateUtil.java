package com.sidutech.express.util;

import android.util.Log;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class DateUtil {
    private static final String TAG = "DateUtil";
    private static final String WX_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static String timestampToStr(long timestamp) {
        return new SimpleDateFormat(WX_DATE_FORMAT).format(new Date(timestamp));
    }

    public static String getCurrentTimeStr() {
        return timestampToStr(System.currentTimeMillis());
    }

    public static String format(long time) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(time));
    }

    public static String formatDateTimeChinese(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat("yyyy年MM月dd日 HH时mm分ss秒").format(date);
    }

    public static Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return new Date();
        }
        try {
            return new Date(Long.parseLong(dateStr));
        } catch (NumberFormatException unused) {
            try {
                return new SimpleDateFormat(WX_DATE_FORMAT, Locale.getDefault()).parse(dateStr);
            } catch (ParseException e) {
                Log.e(TAG, "日期解析失败: " + dateStr, e);
                return new Date();
            }
        }
    }
}
