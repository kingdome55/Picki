package com.sidutech.express.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
import android.util.Log;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.UserIdUtil;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class MonthlyQuotaDao {
    private static final int DEFAULT_MONTHLY_QUOTA = 30;
    private static MonthlyQuotaDao INSTANCE = null;
    private static final String TAG = "MonthlyQuotaDao";
    private final Context context;
    private final ExpressDbHelper dbHelper;

    private MonthlyQuotaDao(Context context) {
        Context applicationContext = context.getApplicationContext();
        this.context = applicationContext;
        this.dbHelper = new ExpressDbHelper(applicationContext);
    }

    public static synchronized MonthlyQuotaDao getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = new MonthlyQuotaDao(context);
        }
        return INSTANCE;
    }

    private String getCurrentYearMonth() {
        return new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
    }

    private String getUserId() {
        String openId = UserIdUtil.getOpenId(this.context);
        OutPutUtil.writeLogToFile(this.context, "getUserId测试" + openId);
        return !TextUtils.isEmpty(openId) ? openId : "";
    }

    public int getCurrentMonthSignedCount() {
        return getMonthSignedCount(getUserId(), getCurrentYearMonth());
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0035 A[DONT_GENERATE, PHI: r4
  0x0035: PHI (r4v3 android.database.Cursor) = (r4v2 android.database.Cursor), (r4v4 android.database.Cursor) binds: [B:15:0x0033, B:9:0x0026] A[DONT_GENERATE, DONT_INLINE]] */
    public int getMonthSignedCount(String userId, String yearMonth) {
        Cursor cursorRawQuery = null;
        try {
            cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT signed_count FROM monthly_quota WHERE user_id = ? AND year_month = ?", new String[]{userId, yearMonth});
            if (cursorRawQuery.moveToFirst()) {
                return cursorRawQuery.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "查询月度签收数量失败", e);
        } finally {
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
        }
        return 0;
    }

    public boolean canSignMore(int selectedCount) {
        // 额度限制已取消
        if (true) {
            return true;
        }
        return getRemainingQuota() >= selectedCount;
    }

    public int getRemainingQuota() {
        // 额度限制已取消，返回 -1 表示不限（UI 层据此显示"不限"）
        if (true) {
            return -1;
        }
        Cursor cursorRawQuery = null;
        try {
            cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT total_quota, signed_count FROM monthly_quota WHERE user_id = ? AND year_month = ?", new String[]{getUserId(), getCurrentYearMonth()});
            if (cursorRawQuery.moveToFirst()) {
                return Math.max(0, cursorRawQuery.getInt(0) - cursorRawQuery.getInt(1));
            }
            if (cursorRawQuery == null) {
                return 30;
            }
        } catch (Exception e) {
            Log.e(TAG, "查询剩余额度失败", e);
            if (cursorRawQuery == null) {
                return 30;
            }
        } finally {
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
        }
        return 30;
    }

    public void addTotalQuota(int extraQuota) {
        int i;
        long j;
        int i2;
        if (extraQuota <= 0) {
            return;
        }
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        String userId = getUserId();
        String currentYearMonth = getCurrentYearMonth();
        long jCurrentTimeMillis = System.currentTimeMillis();
        try {
            try {
                writableDatabase.beginTransaction();
                Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT quota_id, total_quota, signed_count FROM monthly_quota WHERE user_id = ? AND year_month = ?", new String[]{userId, currentYearMonth});
                boolean zMoveToFirst = cursorRawQuery.moveToFirst();
                if (zMoveToFirst) {
                    j = cursorRawQuery.getLong(0);
                    i = cursorRawQuery.getInt(1);
                    i2 = cursorRawQuery.getInt(2);
                } else {
                    i = 30;
                    j = -1;
                    i2 = 0;
                }
                cursorRawQuery.close();
                ContentValues contentValues = new ContentValues();
                contentValues.put(ExpressDbHelper.COLUMN_USER_ID, userId);
                contentValues.put(ExpressDbHelper.COLUMN_YEAR_MONTH, currentYearMonth);
                int i3 = i + extraQuota;
                contentValues.put(ExpressDbHelper.COLUMN_TOTAL_QUOTA, Integer.valueOf(i3));
                contentValues.put(ExpressDbHelper.COLUMN_SIGNED_COUNT, Integer.valueOf(i2));
                contentValues.put(ExpressDbHelper.COLUMN_LAST_UPDATE_TIME, Long.valueOf(jCurrentTimeMillis));
                if (zMoveToFirst) {
                    writableDatabase.update(ExpressDbHelper.TABLE_MONTHLY_QUOTA, contentValues, "quota_id = ?", new String[]{String.valueOf(j)});
                } else {
                    writableDatabase.insert(ExpressDbHelper.TABLE_MONTHLY_QUOTA, null, contentValues);
                }
                writableDatabase.setTransactionSuccessful();
                Log.d(TAG, "总额度已增加: 用户=" + userId + ", 新增=" + extraQuota + ", 当前总额度=" + i3);
            } catch (Exception e) {
                Log.e(TAG, "增加总额度失败", e);
            }
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public void addSignedCount(int count) {
        int i;
        long j;
        int i2;
        if (count <= 0) {
            return;
        }
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        String userId = getUserId();
        String currentYearMonth = getCurrentYearMonth();
        long jCurrentTimeMillis = System.currentTimeMillis();
        try {
            try {
                writableDatabase.beginTransaction();
                Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT quota_id, total_quota, signed_count FROM monthly_quota WHERE user_id = ? AND year_month = ?", new String[]{userId, currentYearMonth});
                boolean zMoveToFirst = cursorRawQuery.moveToFirst();
                if (zMoveToFirst) {
                    j = cursorRawQuery.getLong(0);
                    i = cursorRawQuery.getInt(1);
                    i2 = cursorRawQuery.getInt(2);
                } else {
                    i = 30;
                    j = -1;
                    i2 = 0;
                }
                cursorRawQuery.close();
                ContentValues contentValues = new ContentValues();
                contentValues.put(ExpressDbHelper.COLUMN_USER_ID, userId);
                contentValues.put(ExpressDbHelper.COLUMN_YEAR_MONTH, currentYearMonth);
                contentValues.put(ExpressDbHelper.COLUMN_TOTAL_QUOTA, Integer.valueOf(i));
                int i3 = i2 + count;
                contentValues.put(ExpressDbHelper.COLUMN_SIGNED_COUNT, Integer.valueOf(i3));
                contentValues.put(ExpressDbHelper.COLUMN_LAST_UPDATE_TIME, Long.valueOf(jCurrentTimeMillis));
                if (zMoveToFirst) {
                    writableDatabase.update(ExpressDbHelper.TABLE_MONTHLY_QUOTA, contentValues, "quota_id = ?", new String[]{String.valueOf(j)});
                } else {
                    writableDatabase.insert(ExpressDbHelper.TABLE_MONTHLY_QUOTA, null, contentValues);
                }
                writableDatabase.setTransactionSuccessful();
                Log.d(TAG, "月度签收统计已更新: 用户=" + userId + ", 月份=" + currentYearMonth + ", 新增=" + count + ", 累计=" + i3 + ", 总额度=" + i);
            } catch (Exception e) {
                Log.e(TAG, "更新月度签收统计失败", e);
            }
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public int getTotalQuota() {
        Cursor cursorRawQuery = null;
        try {
            cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT total_quota FROM monthly_quota WHERE user_id = ? AND year_month = ?", new String[]{getUserId(), getCurrentYearMonth()});
            if (cursorRawQuery.moveToFirst()) {
                return cursorRawQuery.getInt(0);
            }
            if (cursorRawQuery == null) {
                return 30;
            }
            return 30;
        } catch (Exception e) {
            Log.e(TAG, "查询总额度失败", e);
            if (cursorRawQuery == null) {
                return 30;
            }
            return 30;
        } finally {
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
        }
    }
}
