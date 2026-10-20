package com.sidutech.express;

import android.app.Application;
import android.content.res.Configuration;
import android.util.Log;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ListenableWorker;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.sidutech.express.heart.AlarmCheckWorker;
import com.sidutech.express.util.AgreementUtil;
import com.sidutech.express.util.LocalModeManager;
import com.sidutech.express.util.OutPutUtil;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

/**
 * 应用入口。
 *
 * M0 变更说明：移除个推（Getui GsManager）与友盟（UMConfigure）的初始化调用。
 * 两者均为"协议同意后才初始化"的合规实现，M0 因无可编译依赖而暂时剥离，
 * 接入方式与调用时机（{@link #initializeSDKsAfterAgreement()}）保持不变。
 * 原有的个推 debug 开关（setDebugEnable(true)）在正式接入时必须改为 false。
 */
public class MyApplication extends Application {
    private static MyApplication mApp;
    public HashMap<String, String> infoMap = new HashMap<>();
    private boolean sdkInitialized = false;

    public static MyApplication getInstance() {
        return mApp;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mApp = this;
        setupPeriodicAlarmCheck();
        setupExceptionHandler();
        LocalModeManager.init(this);
        if (AgreementUtil.isAgreementAccepted(this)) {
            initializeSDKsAfterAgreement();
        }
        Log.d("MyApplication", "onCreate");
    }

    private void setupPeriodicAlarmCheck() {
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "alarmCheck",
                ExistingPeriodicWorkPolicy.REPLACE,
                new PeriodicWorkRequest.Builder((Class<? extends ListenableWorker>) AlarmCheckWorker.class, 1L, TimeUnit.HOURS).build());
    }

    private void setupExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable th) {
                Log.e("GlobalException", "Crash detected", th);
                OutPutUtil.writeLogToFile(MyApplication.this, "全局异常: " + Log.getStackTraceString(th));
            }
        });
    }

    /**
     * 用户点击"同意"协议后调用。M0 只保留入口，三方统计/推送待接入。
     */
    public void initializeSDKsAfterAgreement() {
        if (this.sdkInitialized) {
            Log.d("MyApplication", "SDK 已初始化，跳过");
            return;
        }
        // TODO(M1): 友盟统计 UMConfigure.init / 个推 GsManager.init 在此接入
        this.sdkInitialized = true;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }
}
