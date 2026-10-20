package com.sidutech.express.manager;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

/**
 * 二级页 Banner 广告门面（M0 版本）。
 *
 * 原实现：穿山甲 NativeExpressAd（codeId 103670465，300x150，PRELOAD）。
 * M0 阶段移除 SDK 依赖，行为与 {@link AdManager} 保持一致：
 * 加载直接失败，调用方隐藏容器，布局与调用时序不变。
 */
public class BannerManager {
    private static final String TAG = "BannerManager";

    private final Activity activity;
    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private AdLoadListener adLoadListener;
    private boolean isSdkInitialized = false;

    public interface AdLoadListener {
        void onAdClosed();

        void onAdLoadFailed(int code, String message);

        void onAdLoaded(View adView);
    }

    public BannerManager(Activity activity) {
        this.activity = activity;
        this.context = activity.getApplicationContext();
    }

    public void setAdLoadListener(AdLoadListener listener) {
        this.adLoadListener = listener;
    }

    public void initSDK() {
        if (isSdkInitialized) {
            return;
        }
        isSdkInitialized = true;
        loadBannerAd();
    }

    public boolean isSdkInitialized() {
        return isSdkInitialized;
    }

    public void loadBannerAd() {
        isSdkInitialized = true;
        Log.i(TAG, "广告 SDK 未接入（M0），banner 加载跳过");
        this.mainHandler.post(new Runnable() {
            @Override
            public void run() {
                AdLoadListener listener = BannerManager.this.adLoadListener;
                if (listener != null) {
                    listener.onAdLoadFailed(-1, "广告 SDK 未接入");
                }
            }
        });
    }

    public void destroy() {
        this.adLoadListener = null;
    }

    public boolean isInitialized() {
        return isSdkInitialized;
    }
}
