# app/libs —— 专有 SDK 放置目录

M0 阶段无法通过 Maven 获取的厂商 SDK 放在这里（`implementation fileTree(dir: 'libs', include: ['*.aar','*.jar'])` 已配置）。

## 需要放入的 SDK

| SDK | 包名 | 获取方式 | 对应门面类 |
|---|---|---|---|
| 穿山甲 Pangle（含 mediation） | `com.bytedance.sdk.openadsdk` | 巨量引擎开放平台 → 应用 `5735536` 下载 aar | `advise/AdSdkManager`、`manager/AdManager`、`manager/BannerManager`、`advise/RewardVideoAdManager` |
| 个推 Getui | `com.getui.gs` | 个推开发者中心下载 aar | `MyApplication.initializeSDKsAfterAgreement()` |
| 友盟 U-App | `com.umeng.commonsdk` | 友盟 + 下载 aar | 同上 |

## M0 现状

上述三个 SDK **尚未接入**，当前为实现类内部的"未接入"分支：

- `AdSdkManager.initSdk()` → 立即 `onFail`，启动页据此直接进主页
- `AdManager/BannerManager.loadBannerAd()` → 立即 `onAdLoadFailed`，调用方隐藏广告容器
- `RewardVideoAdManager.loadRewardVideoAd()` → 立即 `onAdLoadFailed`，额度页提示"广告 SDK 未接入"
  （额度发放方法 `grantReward()` 已保留，接入后由 `onRewardArrived` 调用即可恢复闭环）
- `MyApplication` 只保留初始化入口，无实际 SDK 调用

## 接入方式（M1.x）

1. 把 aar 丢进本目录，`assembleDebug` 会自动打包。
2. 在门面类内替换实现，**不要改调用方**（调用方签名已与原实现完全对齐）。
3. 注意 `MyApplication` 里原有的坑：个推 `GsConfig.setDebugEnable(true)` 在 release 包必须关掉。
