package com.sidutech.express.advise;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.sidutech.express.dao.MonthlyQuotaDao;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;

/**
 * 激励视频广告门面（M0 版本）。
 *
 * 原实现：穿山甲 TTRewardVideoAd（codeId 103953997），观看完成回调 onRewardArrived
 * 后调用 {@link MonthlyQuotaDao#addTotalQuota(int)} 发放 5 次额度，每日上限 3 次。
 * M0 阶段移除 SDK 依赖：加载直接失败，额度发放路径与频控计数逻辑原样保留，
 * 接入真实 SDK 后只需在 load/show 内替换实现即可恢复原有变现闭环。
 */
public class RewardVideoAdManager {
    private static final String TAG = "RewardVideoAdManager";
    private static final int DAILY_LIMIT = 3;
    private static final int REWARD_QUOTA = 5;
    private static final String PREFS_NAME = "reward_video_prefs";
    private static final String KEY_WATCH_COUNT = "watch_count";
    private static final String KEY_LAST_WATCH_DATE = "last_watch_date";
    public static final String ACTION_QUOTA_UPDATED = "ACTION_QUOTA_UPDATED";

    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private RewardAdListener listener;
    private boolean isRewardVideoLoading = false;

    /** 与原实现一致的回调契约。 */
    public interface RewardAdListener {
        void onAdClick();

        void onAdClose();

        void onAdLoadFailed(String errorMsg);

        void onAdLoaded();

        void onAdShow();

        void onDailyLimitReached(int limit);

        void onRewardFailed(String reason);

        void onRewardSuccess(int rewardCount);
    }

    public RewardVideoAdManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void setRewardAdListener(RewardAdListener listener) {
        this.listener = listener;
    }

    public void loadRewardVideoAd() {
        if (canWatchToday()) {
            isRewardVideoLoading = true;
            Log.i(TAG, "广告 SDK 未接入（M0），激励视频加载跳过");
        }
        this.mainHandler.post(new Runnable() {
            @Override
            public void run() {
                isRewardVideoLoading = false;
                RewardAdListener l = RewardVideoAdManager.this.listener;
                if (l == null) {
                    return;
                }
                if (!canWatchToday()) {
                    l.onDailyLimitReached(DAILY_LIMIT);
                    return;
                }
                l.onAdLoadFailed("广告 SDK 未接入");
            }
        });
    }

    /**
     * 展示激励视频。M0 无广告可播，直接回调失败，不发放额度。
     */
    public void showRewardVideoAd(Activity activity) {
        this.mainHandler.post(new Runnable() {
            @Override
            public void run() {
                RewardAdListener l = RewardVideoAdManager.this.listener;
                if (l != null) {
                    l.onRewardFailed("广告 SDK 未接入");
                }
            }
        });
    }

    /** 保留发放路径：接入真实 SDK 后由 onRewardArrived 调用。 */
    public void grantReward() {
        incrementWatchCount();
        MonthlyQuotaDao.getInstance(this.context).addTotalQuota(REWARD_QUOTA);
        LocalBroadcastManager.getInstance(this.context)
                .sendBroadcast(new Intent(ACTION_QUOTA_UPDATED));
        writeLogToFile("发放额度 " + REWARD_QUOTA + " 次");
        RewardAdListener l = this.listener;
        if (l != null) {
            l.onRewardSuccess(REWARD_QUOTA);
        }
    }

    public int getTodayRemainingCount() {
        SharedPreferences sp = this.context.getSharedPreferences(PREFS_NAME, 0);
        String last = sp.getString(KEY_LAST_WATCH_DATE, "");
        int count = sp.getInt(KEY_WATCH_COUNT, 0);
        if (getTodayDateString().equals(last)) {
            return Math.max(0, DAILY_LIMIT - count);
        }
        return DAILY_LIMIT;
    }

    public int getTodayWatchedCount() {
        SharedPreferences sp = this.context.getSharedPreferences(PREFS_NAME, 0);
        if (getTodayDateString().equals(sp.getString(KEY_LAST_WATCH_DATE, ""))) {
            return sp.getInt(KEY_WATCH_COUNT, 0);
        }
        return 0;
    }

    public void incrementWatchCount() {
        SharedPreferences sp = this.context.getSharedPreferences(PREFS_NAME, 0);
        String today = getTodayDateString();
        int count = today.equals(sp.getString(KEY_LAST_WATCH_DATE, "")) ? sp.getInt(KEY_WATCH_COUNT, 0) + 1 : 1;
        sp.edit().putInt(KEY_WATCH_COUNT, count).putString(KEY_LAST_WATCH_DATE, today).apply();
        Log.d(TAG, "今日已观看次数: " + count + "/" + DAILY_LIMIT);
    }

    private boolean canWatchToday() {
        return getTodayWatchedCount() < DAILY_LIMIT;
    }

    private String getTodayDateString() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        return year + "-" + (month < 10 ? "0" + month : String.valueOf(month))
                + "-" + (day < 10 ? "0" + day : String.valueOf(day));
    }

    public boolean hasCachedAd() {
        return false;
    }

    public boolean isLoading() {
        return isRewardVideoLoading;
    }

    public void destroy() {
        this.listener = null;
    }

    private void writeLogToFile(String message) {
        try {
            FileWriter fileWriter = new FileWriter(new File(this.context.getExternalFilesDir(null), "ad_debug.log"), true);
            fileWriter.append(new Date() + ": " + message + "\n");
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
