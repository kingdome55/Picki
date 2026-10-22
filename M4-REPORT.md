# M4 交付报告 · 全局 UI 商业化升级（首页 / 身份码 / 我的）

> 分支 `m1-design-system`｜提交 `31a686a`（M2 修复）+ `66f2e88`（M4 主体）
> 基线核对：`m1-stable` → `2a62e5c`；`m2-stable` → `c263c5d`；开工存档 `snap-20261022-1552` → `314590a`
> **构建与自动化验证通过；真机未验证**（本机无设备、SDK 缺 emulator 与系统镜像）

---

## 一、你这轮明确的两件事，都按你说的做了

1. **不要深色**。M2 的 AppTheme 是 DayNight，但页面内容大量硬编码浅色，你的截图正是"黑标题栏 + 白日历卡"的混搭。已在 `MyApplication.onCreate` 锁 `MODE_NIGHT_NO`，全局固定浅色；`values-night` 资源保留但暂不生效，M5 做完整深色适配时删掉这一行即可。
2. **整体按设计稿走**。首页已按截图还原：渐变摘要卡（待取 3 / 本月已签收 12 / 全部签收）→ 白色胶囊分段（待取 3 · 已取 · 日历）→ 分组头 → 卡片列表（公司 chip + 时间 + 取件码块 + 页脚）→ 批量条 → 三导航。

## 二、修改前后的页面结构差异

### 待取快递（首页）

| | 改前（M2） | 改后（M4） |
|---|---|---|
| 首屏 | 标题 → 分段 → 列表，看不到"有多少件" | 标题 → **渐变摘要卡（32sp 待取数 + 本月已签 + 全部签收）** → 分段 → 列表 |
| 分段 | 待取 / 已取 / 日历 | 待取 **带实时件数** / 已取 / 日历 |
| 分组 | MaterialCard 包住整组（卡片套卡片） | **轻量分组头**（站点名 + 编辑 + 排序 + 件数 + 全选）+ 独立卡片 |
| 单条 | 扁平白行，取件码 17sp 黑字，右侧 ⋯ 与复选框 | **卡片**：公司 chip + 时间 / 取件码块（20sp 等宽、浅底、圆角 6）/ 页脚说明 / ⋯ + 复选框 |
| 空态 | 只有导入按钮 | 标题 + 导入按钮 + 必读链接（全新安装也有标题） |
| 批量条 | iOS 蓝图标 + 微信绿按钮 | token 化：白面 + 次级灰图标 + 禁用浅底/可签收品牌金 |

### 身份码

- 分区标题 16sp 硬编码 → `text_body_secondary` + 主文字色
- 卡片：14dp 圆角 + 纯白 → **16dp 圆角 + `color_surface` + 1dp 阴影**；间距 8 → `card_gap`
- 图标块 40 → 44dp，圆角 10 → 12dp
- 页面底 `#F4F6F9` → `color_bg`（与首页一致），左右边距 16 → 20

### 我的

- 颜色全部接 token：`#1c2c3c`（14 处）→ `color_text_primary`，`#c0ccdc`（12 处）→ `color_divider`，`#f0f5fa`（12 处）→ `color_surface_alt`，`#68788c`/`#8f9fb2` → 二/三级文字色
- 卡片底 `card_background`：8dp 圆角 + `#e0e0e0` 描边 → **16dp 圆角 + `color_divider` 发丝描边**（与首页卡片同一语言）
- 主按钮 `btn_orange_background`（`#ffb955`，40dp 圆角）→ **品牌金 + 胶囊**
- 页面底色 → `color_bg`

### 已取

- 卡片绿/蓝（`#4caf50`/`#09bb07`/`#2196f3`）→ `color_success` / `color_text_tertiary`
- 文字黑灰 → `color_text_primary` / `color_text_secondary`；卡片圆角 12 → 16

## 三、逐页修改文件与设计系统复用

| 页面 | 文件 | 复用的 token / 组件 |
|---|---|---|
| 首页壳 | `activity_main2.xml` | `page_margin` `card_padding` `radius_card` `text_display` `text_caption` `bg_brand_gradient` `bg_pill_dark` `bg_segment_*` |
| 首页卡片 | `item_address_express2.xml`（重写） | `bg_card_surface` `bg_code_block` `bg_tag` `text_code` `card_gap` `radius_chip` |
| 首页分组头 | `item_address_group2.xml`（重写） | `space_*` `text_body_secondary` `text_caption` `color_text_tertiary` |
| 摘要卡逻辑 | `MainActivity.updateSummaryCard()` | `expressItemDao.getMonthReceivedCount()`（既有 DAO，无新表/新查询） |
| 身份码 | `MainActivity.createIdentityCard/createSectionTitle` | `radius_card` `card_gap` `text_body_secondary` `color_*` |
| 我的 | `activity_me.xml`、`card_background.xml`、`btn_orange_background.xml` | `color_*` `radius_card` `stroke_hairline` |
| 已取 | `item_received_express_card.xml` 等 3 个 | `color_success` `color_text_*` `radius_card` |

**存量硬编码**：1,127（M1 基线）→ 1,099（M2 后）→ **980**（本轮，R1 色 319→224、R2 字号 239→231、R3 间距 505→491、R4 圆角 36→34）。

## 四、保留的业务功能与回归

「全部签收」是唯一新增的可点元素，它**没有新写业务**：

```java
selectAllItems(true);      // 既有：勾选全部
confirmSignSelected();     // 既有：未登录→登录弹窗；非会员→额度校验/不足弹窗；会员→直接签
```

其余链路一律未动：`SmsReceiver`、`ExpressUtil`、`ExpressItemDao`、`SignHelper`、`MonthlyQuotaDao`、`VipUtil`、`AlarmService`、`ExpressWidgetProvider`、`wxapi/*`、`URL`/`HttpUtils`、`shortcuts.xml`、清单。

| 功能 | 状态 |
|---|---|
| 短信监听/解析/入库 | 未改代码（需真机回归） |
| 单条选择、站点全选、整页全选 | 未改 |
| 批量签收 + 额度扣减 | 未改，新增入口走同一条链路 |
| 单条 ⋯ 菜单（复制/删除/原短信） | 未改 |
| 身份码 3 张码 + 5 个直达 | 未改，仅视觉 |
| 我的页所有入口（会员/额度/邀请/设置/小部件/反馈/协议/注销/退出） | 未改 |
| 桌面小组件 / 通知 / 快捷方式 | 未改 |

## 五、测试、构建与产物

| 项 | 结果 |
|---|---|
| `assembleDebug` | ✅ 7.9 MB |
| `assembleRelease` | ✅ 5.8 MB |
| `testDebugUnitTest` | ✅ 13/13 |
| Token 门禁（comp_*） | ✅ 0 违规 |
| 首页三文件硬编码 | ✅ 0 处 |
| 真机 / 模拟器 | ❌ 不可用 |

```
C:\Users\make\wb-build\takeit\app\outputs\apk\debug\app-debug.apk
C:\Users\make\wb-build\takeit\app\outputs\apk\release\app-release.apk
```

## 六、未解决问题 / 真机待验证 / 风险

**本轮没做完的（下一轮）**
- 「已取」「日历」两个视图仍是旧的动态构建代码，只做了配色 token 化，**结构与首页卡片语言还不完全统一**（尤其日历的月份切换条）。
- `MeActivity` 的内部间距（行高 52/56dp 混用）未统一，只统一了颜色与卡片底。
- VIP / 额度 / 邀请 / 设置菜单等二级页只做了 `AppTheme` 继承，未逐页改造。

**真机待验证（按顺序测）**
1. 首页摘要卡数字与实际待取数一致；签收后数字实时减少
2. 「全部签收」：未登录 → 弹登录；非会员额度不足 → 弹额度不足；正常 → 全部签收成功
3. 卡片取件码在 360dp / 大字号（系统 1.3x）下不截断
4. 分段「待取 3」角标与实际件数同步
5. 身份码 9 个卡片点击跳转正确、底栏不遮挡最后一项
6. 我的页所有入口可进、返回正常，卡片圆角与首页一致
7. 长列表滚动到底，最后一张卡片不被底栏遮挡
8. 三键导航 / 手势导航两种系统栏下底栏位置正确

**风险**
| # | 风险 | 影响 |
|---|---|---|
| R1 | 深色被强制关闭 | 用户在深色系统下看到浅色 App（可接受，优于混搭） |
| R2 | `getMonthReceivedCount()` 在主线程调用 | 数据量大时可能轻微卡顿；原有 `getCount()` 已是同线程，暂不引入线程切换 |
| R3 | 分组头仍是"站点"维度，与设计稿的"日期"维度不同 | 视觉一致但语义不同；改分组维度属于业务变更，未做 |
| R4 | 未真机验证 | 布局细节（间距/遮挡）可能需微调 |

## 七、Git 基线与回退

```
分支      m1-design-system
本轮提交  66f2e88 (M4 主体) + 31a686a (M2 修复：锁定浅色/金色按钮/批量条)
标签      m1-stable → 2a62e5c ｜ m2-stable → c263c5d ｜ snap-20261022-1552 → 314590a
```

回退到本轮之前：`git checkout 31a686a^`（即 M2 原始态）或 `git revert 66f2e88`。
只回退首页：`git checkout 31a686a -- app/src/main/res/layout/item_address_express2.xml app/src/main/res/layout/item_address_group2.xml`。
