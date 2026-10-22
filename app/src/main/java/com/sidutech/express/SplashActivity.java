package com.sidutech.express;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.enmus.MemberType;
import com.sidutech.express.util.VipUtil;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

/**
 * 启动页。
 *
 * M0 变更说明：原实现内联了穿山甲开屏广告（TTAdSdk / CSJSplashAd / MediationSplashManager），
 * 该 SDK 未随反编译产物提供可编译依赖，故此处移除广告渲染，仅保留"停留 → 进入主页"的调度骨架。
 * 广告位与展示策略（首启 7 天内、每日频控、免费永久会员豁免）保留在代码中，供后续接入时复用。
 */
public class SplashActivity extends AppCompatActivity {
    public static final int AD_TIMEOUT = 4000;
    /** M5：开屏广告位已移除，不再保留任何等待时长 */
    private static final int SKIP_DELAY = 0;
    private static final long ONE_DAY_IN_MILLIS = 86400000L;
    private static final long SEVEN_DAYS_IN_MILLIS = 604800000L;

    private FrameLayout splashContainer;
    private boolean mForceGoMain = false;
    private final Handler mHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        this.splashContainer = (FrameLayout) findViewById(R.id.splash_container);
        // 原逻辑：未同意协议时不展示广告直接进主页；同意后展示开屏广告。
        // M0 无广告 SDK，统一走延时进入。
        if (!checkAgreementAccepted()) {
            goToMainActivity();
        } else {
            initSplashAd();
        }
    }

    private int incrementAndGetLaunchCount() {
        SharedPreferences sharedPreferences = getSharedPreferences("app_prefs", 0);
        int i = sharedPreferences.getInt("launch_count", 0) + 1;
        sharedPreferences.edit().putInt("launch_count", i).apply();
        return i;
    }

    private boolean shouldShowAdToday() {
        SharedPreferences sharedPreferences = getSharedPreferences("app_prefs", 0);
        long j = sharedPreferences.getLong("last_ad_show_time", 0L);
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - j < ONE_DAY_IN_MILLIS) {
            return false;
        }
        sharedPreferences.edit().putLong("last_ad_show_time", jCurrentTimeMillis).apply();
        writeLogToFile("记录广告展示时间: " + jCurrentTimeMillis);
        return true;
    }

    private boolean isFreeForever() {
        String planType = VipUtil.getPlanType(this);
        writeLogToFile("记录planType: " + planType);
        return MemberType.FREE_FOREVER.getCode().equals(planType);
    }

    private boolean isFirstLaunch() {
        SharedPreferences sharedPreferences = getSharedPreferences("app_prefs", 0);
        long j = sharedPreferences.getLong("first_use_time", 0L);
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (j != 0) {
            return false;
        }
        sharedPreferences.edit().putLong("first_use_time", jCurrentTimeMillis).apply();
        writeLogToFile("首次使用APP，记录时间: " + jCurrentTimeMillis);
        return true;
    }

    private boolean isNewUserWithin7Days() {
        SharedPreferences sharedPreferences = getSharedPreferences("app_prefs", 0);
        long j = sharedPreferences.getLong("first_use_time", 0L);
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (j != 0) {
            return jCurrentTimeMillis - j < SEVEN_DAYS_IN_MILLIS;
        }
        sharedPreferences.edit().putLong("first_use_time", jCurrentTimeMillis).apply();
        writeLogToFile("记录首次使用时间: " + jCurrentTimeMillis);
        return true;
    }

    private boolean checkAgreementAccepted() {
        return getSharedPreferences("app_prefs", 0).getBoolean("agreement_accepted", false);
    }

    void writeLogToFile(String message) {
        try {
            FileWriter fileWriter = new FileWriter(new File(getExternalFilesDir(null), "app_debug.log"), true);
            fileWriter.append(new Date() + ": " + message + "\n");
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initSplashAd() {
        // M5：原逻辑为等待开屏广告位（3s），现已移除广告位，直接进主页，避免白屏等待
        writeLogToFile("开屏广告位已移除，直接进入主页");
        if (SKIP_DELAY <= 0) {
            goToMainActivity();
        } else {
            this.mHandler.postDelayed(this::goToMainActivity, SKIP_DELAY);
        }
    }

    public void goToMainActivity() {
        this.mHandler.removeCallbacksAndMessages(null);
        startActivity(new Intent(this, (Class<?>) MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        this.mHandler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onResume() {
        if (this.mForceGoMain) {
            goToMainActivity();
        }
        super.onResume();
    }

    @Override
    protected void onStop() {
        super.onStop();
        this.mForceGoMain = true;
    }
}
