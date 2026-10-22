# M5 交付报告（第 1 批）· 显式问题修复 + 页面体验补齐

> 分支 `m1-design-system`｜提交 `99fa805`
> 基线：`m4-stable` → `66f2e88`；`m2-stable` → `c263c5d`；`m1-stable` → `2a62e5c`
> **构建与自动化验证通过；真机未验证**（本机无 adb 设备、SDK 缺 emulator 与系统镜像）

---

## 一、你点名的两个问题：已修

### 1. 首启协议弹窗没改造 → 重做

| | 改前（截图 6） | 改后 |
|---|---|---|
| 主按钮 | `#4299e1` 蓝，`Button` 默认样式 | **品牌金** `@drawable/bg_button_primary`，48dp，近黑字 |
| 次按钮 | `#808080` 灰色实心 | **描边幽灵按钮**（透明底 + 发丝描边），44dp |
| 协议链接 | `#1a4d8c` 深蓝 | `brand_700` 金 |
| 卡片 | 8dp 圆角 + 16dp 内边距 | 16dp 圆角 + 24dp 内边距 |
| 文案 | "请仔细阅读以下协议" | "请阅读并同意以下条款后继续使用" + 14sp 二级灰 |

**同时修掉一个会崩的隐患**：按钮控件从 `Button` 改成 `TextView` 后，`AgreementActivity` 里的 `(Button) findViewById(R.id.btnAgree)` 会抛 `ClassCastException`，已同步改成 `TextView` 强转。弹窗窗口背景设为透明，避免圆角外面套一层白方角。

### 2. 开屏广告等待没删 → 已删

`SplashActivity.SKIP_DELAY` 从 **3000 → 0**，`initSplashAd()` 直接 `goToMainActivity()`。原来那句"开屏广告位已跳过"改成"开屏广告位已移除，直接进入主页"，白屏 3 秒消失。

## 二、本批另外补齐的页面

### 已取（截图 2）
绿色统计卡（`#4caf50` 实底 + `***` 锁）→ **品牌金渐变**，圆角 12→16dp，金底文字统一近黑，分隔条改半透明近黑。数据与 VIP 解锁逻辑一字未动。

### 日历（截图 3）
- 卡片 0 圆角 → **16dp**，与首页卡片同一语言
- 月份条 `#f8f8f8` → `color_surface`
- 翻月按钮 tint `#007aff` → `color_text_secondary`（原来的蓝箭头消失）
- 文字色分三级（主 / 次 / 弱），23 处硬编码清零

### 我的（截图 5）
- 顶部白色 56dp 条 → 页面底色；标题左对齐 20sp（原来是居中 + 返回箭头）
- **从底栏进入时隐藏返回箭头**；从会员页/微信回调等以二级页形式进入时保留

### 其他
- 空态图标：那个玫瑰花位图 → **包裹盒线性矢量图**（72dp，描边 + 金色封条）

## 三、设计系统复用

| 页面 | 复用的 token / 资源 |
|---|---|
| 协议弹窗 | `radius_card` `space_5/6` `text_h2` `text_body_secondary` `bg_button_primary` `bg_button_ghost` `bg_dialog_surface` `color_brand` `brand_700` |
| 已取统计卡 | `bg_brand_gradient` `radius_card` `color_on_brand` `brand_700` |
| 日历 | `radius_card` `space_2/3` `color_surface` `color_bg` `color_text_primary/secondary/tertiary` |
| 我的头部 | `color_bg` `text_h2` `page_margin` |

**存量硬编码**：1,127 → 1,099（M2）→ 980（M4）→ **915**（本批；R1 色 224→179）

## 四、业务回归

| 项 | 状态 |
|---|---|
| 协议同意 → 进主页 | 逻辑未改，只换视图；`agreement_accepted` 判定原样 |
| 开屏 → 主页 | 只去掉等待，`goToMainActivity` 原样 |
| 已取统计（今日/周/月/年 + VIP 解锁） | 只换配色，取值与解锁逻辑未动 |
| 日历月份切换、日期点击、数据口径 | 只换样式，未改 `CalendarManager` 逻辑 |
| 我的页所有入口 | 只改头部显隐，10+ 入口未动 |
| 三导航 / 扫一扫 / 多选 / 批量签收 / 额度 / 会员 / 微信支付 / 短信入库 / 小组件 | 未触碰 |

## 五、测试与构建

| 项 | 结果 |
|---|---|
| `assembleDebug` | ✅ 7.9 MB |
| `assembleRelease` | ✅ 5.8 MB |
| `testDebugUnitTest` | ✅ 13/13 |
| Token 门禁（comp_*） | ✅ 0 违规 |
| 真机 | ❌ 不可用，未验证 |

```
C:\Users\make\wb-build\takeit\app\outputs\apk\debug\app-debug.apk
C:\Users\make\wb-build\takeit\app\outputs\apk\release\app-release.apk
```

## 六、本批**没做**的（下一批）

按你给的 M5 清单，以下仍未改造，本批刻意不碰，避免一次改太多无法定位问题：

1. **VIP / 额度 / 邀请三页**：只继承了 AppTheme，布局仍是旧结构（`activity_vip` 的固定 320dp ListView、`activity_quota_manage`、`activity_invite`）。
2. **设置菜单与二级页**：`activity_settings_menu`、`activity_alarm_setting`、`activity_correction_rules`、`activity_sort_settings`、`activity_address_order`、`activity_customize_button` 未逐页统一行高与分组。
3. **已取列表卡片结构**：只做了配色与统计卡，卡片内部层级未按首页语言重排。
4. **我的页内部行高**：卡片已统一圆角与颜色，但行高 52/56dp 仍混用。
5. **架构整理（第二阶段）**：未动 `MainActivity` 的视图装配代码。理由：当前没有真机验证手段，此时大规模搬代码无法保证状态保持不出错；建议真机跑通后再做。
6. **主线程耗时**：`getMonthReceivedCount()` 在主线程调用（与既有 `getCount()` 同线程），数据量大时可能轻微卡顿，已记入风险。

## 七、真机待验证（本批）

1. 首启协议弹窗：金按钮、幽灵次按钮、勾选后才能同意、点协议可打开网页、不同意能退出
2. 从桌面图标冷启动：**不再白屏等待**，直接进首页/协议页
3. 已取页：统计卡变金色后数字清晰可读，VIP 解锁入口仍可点
4. 日历：翻月箭头为灰色、日历卡 16dp 圆角、月份与日期数据与之前一致
5. 我的：从底栏进入无返回箭头；从会员页返回时箭头出现
6. 待取空态：包裹图标替代玫瑰，导入按钮为金色

## 八、Git 与回退

```
提交   99fa805（M5 第 1 批）
标签   m4-stable → 66f2e88 ｜ m2-stable → c263c5d ｜ m1-stable → 2a62e5c
       开工存档 snap-20261022-1552 → 314590a
回退   git revert 99fa805             # 只撤本批
       git checkout 9cdd83d            # 回到 M4 完成态
       git checkout 99fa805 -- app/src/main/res/layout/dialog_agreement.xml   # 单文件回退
```
