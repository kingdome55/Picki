# M2 交付报告 · 底部三导航与首页布局重构

> 分支 `m1-design-system`（未另开分支）｜提交 `3f263cf` + `c263c5d`｜标签 `m2-stable` → `c263c5d`
> 基线：`m1-stable` → `2a62e5c`，M2 开工存档 `snap-20261022-1552` → `314590a`
> **构建与自动化验证通过；真机未验证**（本机 `adb devices` 为空，SDK 未安装 emulator 与系统镜像，无法启动模拟器）

---

## 一、最终导航结构

```
AgreementActivity（唯一 LAUNCHER：首启协议弹窗 + 桌面快捷方式宿主）   ← M2 未动
  └ SplashActivity（开屏/版本检查）
       └ MainActivity  ← 底部三导航宿主
            ├── Tab1 待取快递 ★默认
            │     ├ 顶部：标题「待取快递」+ 副标题（今天 N 件）· 右上角【扫一扫】
            │     ├ 分段：待取 / 已取 / 日历        ← 页内切换，不进返回栈
            │     ├ 列表：地址分组(AddressGroupAdapter) / 已取(DateGroupAdapter) / 日历(CalendarManager)
            │     └ 空态层 + 批量签收条（多选时出现）
            ├── Tab2 身份码
            │     └ 既有 showIdentityCodeView()：3 张身份码卡 + 5 个「查看待取」直达
            └── Tab3 我的  → MeActivity（独立 Activity，自带同款底栏）
                  ├ 会员 VipActivity / SubscriptionActivity
                  ├ 额度 QuotaManageActivity
                  ├ 邀请 InviteActivity
                  ├ 设置 SettingsMenuActivity → 纠错规则 / 排序 / 站点排序 / 自定义按钮 / 提醒
                  ├ 桌面小部件 WidgetConfigActivity
                  └ 反馈 / FAQ / 协议 / 检查更新 / 注销 / 退出
```

**底栏规格**：3 等分，图标 24dp + 文字 12sp，选中态为品牌金 `#EEC565`（`@color/nav_item_tint` 的 `state_selected`），未选 `#9AA0AA`；顶部分割线 1dp `#EDEEF1`。

## 二、页面迁移映射表

| 原入口 | 原位置 | M2 去向 | 业务影响 |
|---|---|---|---|
| 待取（地址分组列表） | 顶部图标 `btn_address_group` | **Tab1 默认内容** | 无（同一 `showAddressGroupView`） |
| 已取 | 顶部图标 `btn_received` | Tab1 内**分段「已取」** | 无（同一 `showReceivedExpressView`） |
| 日历 | 顶部图标 `btn_calendar` | Tab1 内**分段「日历」** | 无（同一 `showCalendarView`） |
| 身份码 | 顶部图标 `btn_identity`（页内视图） | **Tab2 独立页** | 无（同一 `showIdentityCodeView`） |
| 我的 | 顶部图标 `btn_me`（左上角菜单图标） | **Tab3 独立页** | 无（同一 `MeActivity`） |
| 扫一扫 | 顶部图标 `btn_scan` | 保留在 Tab1 右上角 | 无（同一 `setupScanButton` + 三选弹窗） |
| 广告位 | 列表下方常驻容器 | **移除（含占位）** | 广告 SDK / AdManager / 会员免广告判定全部保留 |
| 空态（暂无信息/导入/必读） | 首页居中叠放 | 保留，移入 `empty_overlay`，改 token 配色 | 无 |
| 批量签收条 | 底部常驻（默认隐藏） | 保留，移到**底栏之上** | 无 |
| 桌面快捷方式 ×6 | 系统入口 | 不动（5 个仍指 `IdentityCodeActivity`） | 无 |
| 桌面小组件 / 通知 / deep link | 系统入口 | 不动 | 无 |

**两个需要你知道的决定**：

1. **「已取 / 日历」放进了 Tab1 内部的分段控件**。三个底栏位已被 待取/身份码/我的 占满，而这两个是「同一批数据的另一种看法」，做成底栏会变成 5 个 tab；做成二级页又会丢掉一屏直达。分段控件是唯一既不丢功能、又不增加导航层级的做法。
2. **「地址分组」不再占用首页入口**。它的能力（按站点聚合 + 站点自定义排序）已由 `AddressOrderActivity` 承接，入口在「我的 → 取件偏好 → 取件码排序/站点排序」。**这是本轮唯一被移动位置的入口**，如果你认为它高频，我可以在 Tab1 加回一个入口。

## 三、实现方式（为什么这么拆）

| 关注点 | 做法 | 原因 |
|---|---|---|
| Tab1 / Tab2 | 同一个 `MainActivity`，`switchToView()` 复用既有五套视图 | 列表、日历、身份码都是代码动态构建的，换 Fragment 等于重写装配逻辑，风险远大于收益 |
| Tab3 | **保留 `MeActivity`**，只在外层加一层容器承载底栏 | `WXEntryActivity` / `WXPayEntryActivity` / `VipActivity` 等 10+ 处会 relaunch `MeActivity` 并靠 `onNewIntent` + `EXTRA REFRESH_VIP_DATA` 回传登录/支付结果——改成 Fragment 会打断这条已冻结的业务链 |
| Tab 切换 | `openTab(int)` 统一入口；重复点当前 tab 只刷新不重建 | 避免"点两下就重查一次库" |
| 状态保持 | 列表滚动位置按 viewType 记忆（`captureScroll` / `restoreScroll`），数据落地后恢复；`MeActivity` 用静态字段记住 ScrollView 位置 | 满足"切换不回到顶部" |
| 返回键 | Tab 切换不进栈；`MeActivity` 返回 → 首页恢复到进入前的 tab | 与"页内切换不入栈"一致 |
| 从会员页进「我的」再点底栏 | `finishToTab()` 判断来源：来自首页 → setResult 切页；来自其他页 → `CLEAR_TOP` 回首页 | 否则会退回会员页，表现为导航错乱 |

**关于 `<include>` 的一个坑**：`ConstraintLayout` 的约束属性写在 `<include>` 上不保证生效（官方只保证 `layout_*` 基础属性），会把底栏摆到 (0,0)。因此两个 include 外面各套了一层 `FrameLayout` 承载约束与 id（`bottom_action_bar` / `bottom_nav_host`）。

## 四、变更文件清单

| 文件 | 变更 | 说明 |
|---|---|---|
| `res/layout/activity_main2.xml` | 重写（188 → 233 行） | 标题区 + 扫一扫 / 分段 / 内容 / 空态层 / 批量条 / 底栏；移除广告容器 |
| `res/layout/comp_bottom_nav.xml` | 新增 | 三 Tab 底栏组件，两处复用 |
| `res/layout/activity_me.xml` | 首尾各改一处 | 根节点 ScrollView → LinearLayout 包一层，保住 `scrollView` 原 id |
| `res/drawable/ic_nav_pending|identity|me.xml` | 新增 | 24dp 线性图标 |
| `res/drawable/bg_segment_track.xml`、`bg_segment_item.xml` | 新增 | 分段控件底 / 选中胶囊（`state_selected`） |
| `res/color/nav_item_tint.xml` | 新增 | 底栏图标与文字共用色板 |
| `java/.../MainActivity.java` | +410 −? | 新增 `setupBottomNav/openTab/selectSegment/applyTabChrome/updateNavSelection/openMeTab/onActivityResult` + 滚动记忆；删除顶部 5 按钮绑定与旧选中逻辑；`initBanner` 置空并注明恢复方式 |
| `java/.../MeActivity.java` | +100 | 底栏绑定、`finishToTab`、滚动位置记忆、`EXTRA_FROM_MAIN_TAB / EXTRA_RETURN_TAB` |

**未改动**：`SmsReceiver`、`ExpressUtil`、`ExpressItemDao`、`ExpressDbHelper`、`MonthlyQuotaDao`、`SignHelper`、`VipUtil`/`UserInfoUtil`、`AlarmService`、`ExpressWidgetProvider`、`wxapi/*`、`URL`/`HttpUtils`、`widget_express.xml`、`shortcuts.xml`、清单。

## 五、构建与测试

| 项 | 结果 |
|---|---|
| `assembleDebug` | ✅ 7.9 MB（M1 为 7.3 MB，+0.6 MB 为底栏与布局） |
| `assembleRelease` | ✅ 5.8 MB |
| `testDebugUnitTest` | ✅ **13/13 通过**（DesignTokenTest 全绿） |
| `tools/check_design_tokens.py` | ✅ 0 违规（新组件全部走 token） |
| 存量硬编码 | 1,127 → **1,099** 条（删掉旧头部/广告容器的硬编码） |
| APK 结构校验 | `aapt2 dump xmltree` 确认：广告容器 0 命中、三 Tab id 存在、include 已展开 |
| 真机 / 模拟器 | ❌ **不可用**（无设备、无 emulator、无系统镜像） |

产物：
```
C:\Users\make\wb-build\takeit\app\outputs\apk\debug\app-debug.apk      (7.9 MB)
C:\Users\make\wb-build\takeit\app\outputs\apk\release\app-release.apk (5.8 MB)
```

## 六、待真机验证（未验证即未通过，逐项打勾再算验收）

- [ ] 底栏三 Tab 显示正确，选中态为金色，切换无闪烁
- [ ] 冷启动默认进入「待取快递」，非首启恢复上次 tab
- [ ] 扫一扫在右上角，点击弹出微信/拼多多/淘宝三选并能调起对应 App
- [ ] 待取列表卡片、取件码显示与复制正常
- [ ] 长按进入多选 → 底栏上方出现批量条 → 批量签收成功后列表刷新、额度 −N
- [ ] 「已取」「日历」分段切换正常，日历月切换正常
- [ ] 身份码页 3 张码 + 5 个直达卡可点、能跳转对应 App
- [ ] 「我的」页登录/会员/额度/邀请/设置全部入口可达；底栏 待取/身份码 能正确回首页
- [ ] 列表滚动到中部后切到 身份码 再切回，位置不跳回顶部
- [ ] 底部内容不被导航栏遮挡（含手势条机型与 3 键导航）
- [ ] 深色系统下底栏与标题区不出现白底白字（本轮未做深色适配，属 M5）
- [ ] 短信→入库→列表刷新主链路仍正常（`SmsReceiver` 未改，但需回归确认）

## 七、已知风险

| # | 风险 | 影响 | 处置 |
|---|---|---|---|
| R1 | 无真机验证，布局像素级问题（底栏高度、标题区留白）只能靠静态推断 | 可能出现视觉瑕疵 | 装包后按第六节逐项过；改 `comp_bottom_nav` / `activity_main2` 单文件即可修 |
| R2 | 「地址分组」入口位置变化 | 老用户找不到 | 已给替代路径；若反馈强烈，Tab1 加回入口（1 处布局 + 1 行监听） |
| R3 | `MeActivity` 仍是独立 Activity，切到「我的」会重建一次（含一次网络请求 `loadUserData`） | 轻微卡顿/闪烁 | 已用 `overridePendingTransition(0,0)` + 滚动记忆弱化；彻底解决需 M3 抽象 ViewModel 层 |
| R4 | `MainActivity` 从 2694 → 2832 行（加了导航编排） | 可维护性 | 本轮按"不做机械重构"约束未拆；M3 把列表装配外移到 `HomeViewController` |
| R5 | 广告位移除后，若将来接入穿山甲需要重新决定位置 | 收入相关 | `initBanner()` 已留恢复注释，AdManager 与会员判定未删 |
| R6 | 底栏在 3 键导航机型可能贴近系统栏 | 观感 | 当前非 edge-to-edge，系统自动留白；若真机发现过近，给根布局加 `fitsSystemWindows` |

## 八、回退方法

```bash
cd takeit
# 回到 M2 之前（M1 完成态，含 M1 报告）
git checkout 314590a          # 或 git checkout m1-stable（不含 M1-REPORT.md）

# 只回退 M2 的两次提交，保留分支
git revert --no-edit c263c5d 3f263cf

# 看两次提交改了什么
git diff 314590a..HEAD -- app/src/main/res/layout/activity_main2.xml
```

标签：`snap-20261022-1552`（M2 前）、`m2-stable`（M2 后）。

## 九、下一轮建议

1. **真机回归**（第六节）——这是唯一能判定本轮是否真正完成的动作。
2. M3 付费三页（VIP / 额度 / 邀请）重做 + `MainActivity` 视图装配外移（目标 ≤ 900 行）。
3. 深色模式随 M5 统一做；本轮底栏已用语义色，切换 `values-night` 即生效。
