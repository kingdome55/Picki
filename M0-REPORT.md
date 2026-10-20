# M0 交付报告 · 可编译工程骨架

> 目标：把 jadx 反编译产物还原成能 `assembleDebug` / `assembleRelease` 的 Android 工程，为后续 UI 重构提供可改动、可验证的基线。
> 结论：**已达成**。Debug 7.3 MB / Release 5.8 MB 均可产出，包名与版本号与原包一致。

---

## 1. 工程参数

| 项 | 值 | 说明 |
|---|---|---|
| 构建链 | Gradle 8.12 + AGP 8.9.1 + JDK 17 | 全部来自本机缓存，离线可构建 |
| 包名 | `com.sidutech.express` | 与原包一致 |
| 版本 | versionCode 51 / versionName 3.1.4 | 与原包一致 |
| SDK | compileSdk 35 / minSdk 26 / **targetSdk 33** | targetSdk 刻意保持 33：提到 34+ 需要补前台服务类型声明，属于行为变更，留到 M5 |
| 语言 | Java 17（desugar 开启） | 自有代码纯 Java，无 Kotlin |
| 签名 | `keystore/m0-release.jks`（CN=takeit，v2） | 与原包 `CN=wulin` 不同，见 §5 |

**路径注意**：工程在中文路径下，`gradle.properties` 已加 `android.overridePathCheck=true`，否则 AGP 直接拒绝构建。

## 2. 迁移规模

| 资产 | 原始 APK | 迁入工程 | 处置 |
|---|---|---|---|
| 代码 | 3 个 dex，9,021 个类 | **156 个类 / 19,471 行** | 只迁 `com.sidutech.express` + `cn.pickup.launcher`；剔除 `R.java`、`BuildConfig.java`（由 AGP 生成） |
| 资源 | 1,262 个文件 / 957 个目录 | **179 个文件** | 按"代码引用 → XML 引用"闭包提取，库资源走 AAR |
| 清单 | 859 行 / 123 个组件 | **26 个自有组件 + FileProvider** | 剔除 97 个三方组件（穿山甲 55、个推/友盟、androidx 自动合并的） |

资源闭包脚本：`tools/migrate_res.py`（可重跑）；清单生成脚本：`tools/make_manifest.py`（可重跑）。

## 3. 三方依赖处置

| 能力 | 处置 |
|---|---|
| appcompat / material / recyclerview / constraintlayout / cardview / work / localbroadcastmanager / okhttp / gson / glide / 微信 SDK | Maven 直连（阿里云镜像） |
| **穿山甲 Pangle** | **门面化**：`AdSdkManager` / `AdManager` / `BannerManager` / `RewardVideoAdManager` 保留原公开 API，内部走"未接入"分支 |
| **个推 Getui** | 从 `MyApplication` 与 `MainActivity` 剥离，保留初始化入口 |
| **友盟 Umeng** | 同上 |

接入方式见 `app/libs/README.md`。**调用方签名与原实现完全一致**，后续替换实现不需要改业务代码。

## 4. 修复的反编译缺陷（约 500 处）

| # | 缺陷 | 数量 | 处理 |
|---|---|---|---|
| 1 | 合成 lambda 字段 `this.f$0`（未声明字段） | 281 处 / 32 文件 | 按方法声明所在类回填正确限定名（含嵌套类、匿名类） |
| 2 | `extends RecyclerView.Adapter<ViewHolder>` 用简单名引用同级内部类 | 9 处 | 补全为 `Outer.ViewHolder`（Java 不允许在 extends 子句里用未限定名） |
| 3 | catch 变量与实体不一致 / 非法 multi-catch（`A | Exception`） | ~250 处 | 变量名对齐，非法组合收敛为 `Exception` |
| 4 | try-with-resources 还原残留（`th = th2;` 引用未声明变量、`catch (...) {{`） | 216 + 11 处 | 删除无效赋值、修正大括号 |
| 5 | 三方 SDK 常量被内联成符号名 | 13 文件 | 见 §5 常量还原表 |
| 6 | 方法级兜底修复 | 12 处 | `FileUtil`/`FileUtils` 重写、`ExpressUtil.extractCompany` 重写、`DateUtil.parseDate` 重写、OkHttp 4 API（`getContentLength`→`contentLength`）、`Worker.doWork` 去 `throws`、缺失 lambda 按语义补 |

修复脚本：`tools/fix_sdk_consts.py`、`tools/fix_syntax.py`、`tools/fix_hoist.py`（保留以便追溯）。

### 常量还原表（原值不可见，按运行时语义取值）

| 原符号 | 还原值 | 依据 |
|---|---|---|
| `C.ENCODING_PCM_MU_LAW` | `Intent.FLAG_ACTIVITY_NEW_TASK` | 用于外部 App 跳转的 flags |
| `PushUIConfig.dismissTime` | 3000 / 5000 ms | 广告关闭延时、小组件轮询档位 |
| `MediaPlayer.MEDIA_PLAYER_OPTION_ENABLE_DEMUXER_STALL` | `360`（dp） | `dpToPx()` 后作为分享图宽度 |
| `AVMDLDataLoader.KeyIsEnableEventInfo` | `0` | PendingIntent requestCode |
| `MediationConstant.ADN_XIAOMI` | `"xiaomi"` | 与 `Build.MANUFACTURER` 比对 |
| `SdkVersion.MINI_VERSION` | `"mini"` | 作为 appCode 上报字段 |
| `PluginConstants.KEY_ERROR_CODE` | `"error_code"` | JSON / map 的 key |
| `f.y` | `"body"` | 短信内容列名（同处已有 `"body"` 字面量） |

## 5. 与原包的差异（上线前必须处理）

1. **签名不同** — 原包 `CN=wulin`，重打包用 `CN=takeit`。新包无法覆盖安装原包，老用户必须卸载重装（会丢本地数据）。正式发布前要么拿到原 keystore，要么接受一次迁移。
2. **广告缺失** — 无开屏、无 banner、无激励视频。免费额度的"看视频 +5 次"通道不可用（额度页会明确提示）。
3. **推送/统计缺失** — 无个推推送、无友盟统计。
4. **行为差异 3 处**（均为反编译 lambda 缺失后的语义重建）：
   - 取消签收后的刷新 → 依赖 `SignHelper` 内部刷新
   - 登录成功后重新导入短信 → 直接复用 `importExpressFromSMS(false)`
   - 短信导入完成后 → `refreshViewData(currentView)`
5. **`AlarmService` 未声明** —— 原包清单里本来就没有它（死代码），M0 不补。

## 6. 验证结果

| 项 | 结果 |
|---|---|
| `assembleDebug` | ✅ 7.3 MB，debug 签名 |
| `assembleRelease` | ✅ 5.8 MB，v2 签名 `CN=takeit` |
| 包名 / 版本 / minSdk / targetSdk | ✅ 与原包一致 |
| 启动入口 | ✅ `AgreementActivity`（与原包一致） |
| 组件数 | 41（26 自有 + 15 由 AAR 合并） |

**尚未验证（需真机）**：短信 → 解析 → 入库 → 卡片刷新全链路；微信登录/支付回调；桌面小组件添加流程；各页面渲染（资源闭包里漏掉的图片不会编译报错，只会在运行时空白）。

## 7. 已知遗留（进入 M1 前需知）

- 代码未混淆、无单元测试 —— M0 刻意保留可读性便于重构。
- `MainActivity` 2694 行、`MeActivity` 1357 行仍是单体，M2 拆。
- 4 个零引用实体（`CarAddInfo`/`CarAdminInfo`/`CartInfo`/`TravelRecord`）仍在，M2 一并删。
- 权限仍是超集（背景定位/蓝牙/读电话状态等来自已剥离的广告 SDK，可以开始清理了）。

## 8. 常用命令

```bash
# 位置：takeit/
GRADLE="$HOME/.gradle/wrapper/dists/gradle-8.12-all/1p1uydq8yj1sasz9nv4vi7w7v/gradle-8.12/bin/gradle"
"$GRADLE" :app:assembleDebug
"$GRADLE" :app:assembleRelease
```

产物：`app/build/outputs/apk/{debug,release}/`
