package com.sidutech.express.advise;

import android.content.Context;
import android.util.Log;

/**
 * 广告 SDK 门面（M0 版本）。
 *
 * 原实现直接调用穿山甲（Pangle）mediation SDK：TTAdSdk.init / start，
 * 并注入 TTCustomController 与 MediationPrivacyConfig（设备标识、位置、Wi-Fi 状态授权）。
 * 该 SDK 未随反编译产物提供可编译依赖，M0 阶段抽象为门面，默认走"未接入"分支：
 * 所有广告位静默失败，业务主流程（短信解析 / 卡片 / 签收 / 额度）不受影响。
 *
 * 后续接入真实 SDK 时，只需在 {@link #initSdk} 内替换实现，调用方零改动。
 */
public class AdSdkManager {
    private static final String TAG = "AdSdkManager";

    /** 与原实现一致的初始化回调。 */
    public interface InitCallback {
        void onFail(int code, String msg);

        void onSuccess();
    }

    private static volatile AdSdkManager instance;

    private volatile boolean isInitialized = false;
    private final Object initLock = new Object();

    private AdSdkManager() {
    }

    public static AdSdkManager getInstance() {
        if (instance == null) {
            synchronized (AdSdkManager.class) {
                if (instance == null) {
                    instance = new AdSdkManager();
                }
            }
        }
        return instance;
    }

    /**
     * 初始化广告 SDK。
     * M0：立即回调失败，调用方（启动页）据此直接进入主页。
     */
    public void initSdk(Context context, InitCallback callback) {
        Log.i(TAG, "广告 SDK 未接入（M0），跳过初始化");
        if (callback != null) {
            callback.onFail(-1, "广告 SDK 未接入");
        }
    }

    public boolean isSdkReady() {
        return isInitialized;
    }

    public boolean waitForInit(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        synchronized (initLock) {
            while (!isInitialized && System.currentTimeMillis() < deadline) {
                try {
                    initLock.wait(Math.min(200L, Math.max(1L, deadline - System.currentTimeMillis())));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        return isInitialized;
    }
}
