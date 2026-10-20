package com.sidutech.express.manager;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

/**
 * 主界面 Banner（信息流自渲染）广告门面（M0 版本）。
 *
 * 原实现：穿山甲 NativeExpressAd（codeId 103738826，320x250），
 * 包含 dislike 面板、下载类广告跳转拦截、渲染回调等完整逻辑。
 * M0 阶段移除 SDK 依赖，统一回调 onAdLoadFailed，调用方据此隐藏广告容器，
 * 布局与加载时机保持不变，便于后续接入真实 SDK 时"只换实现、不动调用方"。
 */
public class AdManager {
    private static final String TAG = "AdManager";

    private final Activity activity;
    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private AdLoadListener adLoadListener;
    private boolean isSdkInitialized = false;

    /** 与原实现一致的加载回调契约。 */
    public interface AdLoadListener {
        void onAdClosed();

        void onAdLoadFailed(int code, String message);

        void onAdLoaded(View adView);
    }

    public AdManager(Activity activity) {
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
        Log.i(TAG, "广告 SDK 未接入（M0），banner 加载跳过");
        this.mainHandler.post(new Runnable() {
            @Override
            public void run() {
                AdLoadListener listener = AdManager.this.adLoadListener;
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
