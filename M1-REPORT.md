# M1 交付报告 · 设计系统地基

> 分支：`m1-design-system` ｜ 提交：`2a62e5c` ｜ 标签：`m1-stable`
> 基线：`m0-stable` → `f9437e3`（M1 前最后一个提交为 `044e2bc`）
> 结论：**构建与自动化验证通过；真机未验证，不宣称完整验收。**

---

## 0. 开工前的基线核对（按纪律执行）

| 项 | 结果 |
|---|---|
| 工作区 | 干净（`git status --porcelain` = 0 条） |
| 当前分支 | `master` @ `044e2bc` |
| `m0-stable` 指向 | `f9437e3`（M0 收官提交） |
| 操作 | 从 `044e2bc` 新建 `m1-design-system`，**未移动、未覆盖任何既有 tag 与提交** |

### 一个必须先说明的偏差

任务要求"完善现有 `AppTheme`"，但**当前工程里 `AppTheme` 并不存在**——原 APK 里有（空实现，继承 `Theme.AppCompat.Light.DarkActionBar`），M0 迁移时按"代码/清单引用闭包"提取资源，`AppTheme` 无任何引用，被当作无用资源剔除。

因此 M1 的处理是：**新建一个完整的 `AppTheme`**（`Theme.MaterialComponents.DayNight.NoActionBar`），而非在原空壳上打补丁。同时保留旧主题 `Theme.MyApplication` / `Theme.MyApplication.NoTitle` / `Theme.WidgetConfig` **一字未改**，旧页面继续使用它们。

---

## 1. 变更文件清单（31 个文件，+1,786 行）

### 1.1 新增 · Token（5 个）

| 文件 | 内容 |
|---|---|
| `res/values/tokens_colors.xml` | 40 个颜色：L1 基础层（品牌金 5 档、中性灰 8 档、语义 3 档）+ L2 语义层（24 个 `color_*`） |
| `res/values/tokens_dimens.xml` | 40 个尺寸：间距 8 档（4 的倍数）、圆角 4 档、描边 2 档、图标/触达 5 档、组件固定尺寸 6 档、字号 8 档 |
| `res/values/tokens_type.xml` | 9 个 `TextAppearance.App.*`（Display/H1/H2/Body/BodySecondary/Caption/Code/CodeLarge/Button） |
| `res/values/tokens_shapes.xml` | 16 个样式：4 个 ShapeApp + Card + 4 种按钮 + 2 种标签 + CodeBlock + 文本/分组头 |
| `res/values-night/tokens_colors.xml` | 17 个深色覆盖（**只覆盖 `color_*` 语义层，不动 L1**） |
| `res/values-night/tokens_bools.xml` | 系统栏明暗开关 |

### 1.2 新增 · 主题（1 个）

`res/values/themes.xml`：6 个样式
- `AppTheme`：补齐 `colorPrimary/colorSurface/colorOnSurface/windowBackground`、`android:statusBarColor`（透明）、**`android:windowLightStatusBar`**、`android:navigationBarColor`、**`android:windowLightNavigationBar`**、`android:forceDarkAllowed=false`、形状与三个组件默认样式
- `AppTheme.NoActionBar`（语义别名）、`AppTheme.Dialog`、`AppTheme.BottomSheet`、`Widget.App.BottomSheet`、`ShapeApp.Sheet`

### 1.3 新增 · 组件（10 个布局 + 6 个 drawable）

| 组件 | 文件 | 行数 |
|---|---|---|
| 卡片容器 | `comp_card.xml` | 12 |
| 列表项 | `comp_list_item.xml` | 51 |
| 标签 | `comp_tag.xml` | 7 |
| **取件码展示** | `comp_code_display.xml` | 21 |
| 渐变数据卡 | `comp_stat_card.xml` | 44 |
| 空态 | `comp_empty_state.xml` | 46 |
| 错误态 | `comp_error_state.xml` | 34 |
| 加载态（骨架） | `comp_skeleton_list.xml` + `comp_skeleton_item.xml` | 40 |
| 对话框内容 | `comp_dialog.xml` | 46 |
| 背景 | `bg_brand_gradient` / `bg_tag` / `bg_tag_neutral` / `bg_code_block` / `bg_skeleton` / `bg_icon_circle` | 46 |

### 1.4 新增 · 代码

| 文件 | 说明 |
|---|---|
| `design/AppComponents.java`（256 行） | 组件绑定层：`inflateXxx` + `bindXxx`。纯视图，无业务、无网络、无数据库。**含 Material 主题检测降级**（旧页面若调用对话框，自动退化为 AppCompat AlertDialog 而不是崩溃） |
| `src/debug/.../DesignGalleryActivity.java`（202 行） | 设计系统预览页，**仅 debug**，release 包已验证不含此类 |
| `src/debug/res/layout/*`（2 个） | 预览页布局 + 真实样式按钮验证布局 |
| `src/test/.../DesignTokenTest.java`（323 行） | 13 个 token 一致性用例 |

### 1.5 新增 · 工具

`tools/check_design_tokens.py`：4 条规则（R1 颜色 / R2 字号 / R3 间距 / R4 圆角）+ R5 组件 id 前缀，支持门禁模式与 `--all` 全量基线。

### 1.6 **唯一被修改的既有文件**

`app/build.gradle`（+20 行，两处）：
1. `testImplementation 'junit:junit:4.13.2'`
2. **非 ASCII 路径下的 buildDir 重定向**（见 §5.1，这是让测试能跑起来的必要修复）

> 旧资源、旧布局、旧 Java、清单：**0 改动**（`git diff --name-only` 只有 `app/build.gradle`）。

---

## 2. Token 规范

### 2.1 分层

```
L1 基础层  brand_50..700 / neutral_0..900 / semantic_*    ← 只在 token 文件内部引用
L2 语义层  color_brand / color_text_primary / color_surface ...  ← 页面与组件只引用这一层
L3 组件层  Widget.App.* / TextAppearance.App.*           ← 组件样式，引用 L2
```

### 2.2 关键取值

| 类别 | 取值 |
|---|---|
| 品牌金 | `brand_50 #FFFDF7` · `brand_100 #FBE7B2` · `brand_200 #F5D68D` · **`brand_500 #EEC565`** · `brand_700 #C9A24A` |
| 中性 | `neutral_0 #FFFFFF` · `50 #F6F7FB` · `100 #F0F1F5` · `200 #EDEEF1` · `400 #C4C8D0` · `500 #9AA0AA` · `600 #5A5F66` · `900 #141619` |
| 语义 | 成功 `#1FA463` · 警示 `#E5A100` · 危险 `#E5484D` |
| 间距 | 4 / 8 / 12 / 16 / 20 / 24 / 32（+0）；页面边距 20，卡片内边距 16 |
| 圆角 | 卡片 16 · 按钮 14 · 标签 6 · 胶囊 99 |
| 字号 | 32 / 24 / 20 / 16 / 14 / 12 + 取件码 20（等宽、`tnum`、字距 0.03）+ 28（大号取件码） |
| 触达 | 最小 44dp；按钮高 52dp |

### 2.3 硬约束（已被测试锁死）

- **金底不用白字**：`color_on_brand = neutral_900`，`Test#brandForeground_meetsContrast` 断言对比度 ≥ 4.5（实测金底深字通过；白字只有 2.0:1 会直接测试失败）
- 间距必须 4 的倍数
- 圆角只允许 6/14/16/99
- 深色只覆盖语义层，禁止覆盖 L1

---

## 3. 组件清单与 API

| 组件 | API（`AppComponents`） | 关键 id |
|---|---|---|
| 卡片 | `inflateCard(inflater,parent) → ViewGroup` | `app_card_content` |
| 列表项 | `inflateListItem` / `bindListItem(v, title, subtitle, value, showArrow, onClick)` | `app_item_title/subtitle/value/arrow` |
| 标签 | `inflateTag` / `bindTag(tag, text, neutral)` | `app_tag_text` |
| **取件码** | `inflateCodeDisplay` / `bindCodeDisplay(v, label, code)` | `app_code_label/app_code_text` |
| 数据卡 | `inflateStatCard` / `bindStatCard(v, value, caption, trailing, onClick)` | `app_stat_value/caption/trailing` |
| 空态 | `inflateEmptyState` / `bindEmptyState(v, title, subtitle, actionText, action)` | `app_empty_icon/title/subtitle/action` |
| 错误态 | `inflateErrorState` / `bindErrorState(v, message, retryText, retry)` | `app_error_icon/message/retry` |
| 加载态 | `inflateSkeleton(inflater,parent)` | — |
| 对话框 | `showDialog(ctx, title, msg, positive, onPositive, negative, onNegative)` | — |

**约定**：新组件 id 一律 `app_` 前缀（测试强制）；`comp_*.xml` 内不许出现色值/字面量 sp/非 token 间距（测试强制）。

---

## 4. 构建与测试结果

| 项 | 结果 |
|---|---|
| `assembleDebug` | ✅ **7.3 MB**（与 M0 持平，说明新增资源开销可忽略） |
| `assembleRelease` | ✅ **5.8 MB**，v2 签名 `CN=takeit` |
| `testDebugUnitTest` | ✅ **13 / 13 通过，0 失败** |
| 门禁脚本（comp_* 组件） | ✅ **0 违规** |
| release 包隔离 | ✅ 已确认 release 中**不含** `DesignGalleryActivity` |
| debug 包入口 | 2 个 launcher：`AgreementActivity`（业务）+ `DesignGalleryActivity`（设计系统，仅 debug） |

产物路径（因 buildDir 重定向，见 §5.1）：
```
C:\Users\make\wb-build\takeit\app\outputs\apk\debug\app-debug.apk
C:\Users\make\wb-build\takeit\app\outputs\apk\release\app-release.apk
```

### 13 个测试覆盖

`semanticColors_areCompleteAndResolvable` · `darkMode_onlyOverridesSemanticLayer` · `brandForeground_meetsContrast` · `primaryTextOnBackground_meetsContrast` · `secondaryTextOnSurface_meetsContrast` · `spacingTokens_areMultiplesOf4` · `radiusTokens_areControlled` · `fontSizeTokens_areSevenLevels` · `componentLayouts_haveNoHardcodedColors` · `componentLayouts_haveNoLiteralSp` · `componentLayouts_spacingOnlyFromTokens` · `componentIds_useAppPrefix` · `appTheme_definesSystemBarsAndBrand`

---

## 5. 兼容性与风险

### 5.1 已修复：非 ASCII 工程路径导致单元测试无法加载（**重要**）

现象：`assembleDebug` 正常，但 `testDebugUnitTest` 报 `ClassNotFoundException: com.sidutech.express.design.DesignTokenTest`，测试类明明已编译到 `intermediates/javac/debugUnitTest/.../classes` 且在 testClasspath 中。

定位：Gradle 测试 worker 无法解析 classpath 中含中文的条目（工程在 `…/文件夹/取件婆婆app/takeit`）。把 buildDir 指到 `C:/wb_build_takeit/app` 后，同一份代码 13 个用例全绿，确认根因。

修复：`app/build.gradle` 顶部判断工程路径是否含非 ASCII 字符，含则把 `layout.buildDirectory` 切到 `~/wb-build/takeit/app`（可用 `-PtakeitAsciiBuildRoot=` 覆盖）。路径全 ASCII 的机器行为不变。

副作用：**APK 与测试报告路径变了**（见 §4），`app/build/` 目录不再产出。这是为让"自动化测试可执行"付出的必要代价，已在报告中显式记录。

### 5.2 旧页面兼容性检查（静态）

| 检查项 | 结论 |
|---|---|
| 旧主题是否被改动 | ❌ 未改动（`styles.xml` 零 diff） |
| 旧页面是否引用 `AppTheme` | ❌ 无引用（清单里只有 `Theme.MyApplication*` / `Theme.WidgetConfig` / `Theme.AppCompat.Light.NoActionBar`） |
| 新资源是否与旧资源重名 | ✅ 无冲突（resources 合并与链接均通过） |
| 深色模式是否会影响旧页面 | ✅ **不会**：旧主题父级是 `Theme.AppCompat.Light.*`（非 DayNight），系统深色模式下旧页面外观不变 |
| 新组件在旧主题下是否可用 | ⚠️ 部分可用：`MaterialButton/MaterialCardView` 在 AppCompat 主题下会抛异常，`AppComponents` 已对**对话框**做降级；控件类组件应只在 `AppTheme` 页面使用（M2 起新页面统一用 `AppTheme`） |
| 旧页面视觉是否变化 | 静态判定为**无变化**（无 diff + 无引用），但**真机未验证** |

### 5.3 剩余风险

| 风险 | 级别 | 说明 |
|---|---|---|
| 真机渲染未验证 | 高 | 渐变方向、`monospace` 在中文字体下的等宽效果、深色对比度，均需上机确认 |
| `theme` 属性继承链 | 中 | `AppTheme` 用 MaterialComponents，若 M2 迁移时个别旧页面直接换主题，可能暴露原生控件样式差异 |
| buildDir 重定向 | 中 | 影响产物路径与 IDE 索引；团队协作时需知会 |
| `android:tint` 已废弃 | 低 | 图标着色用 `app:tint` 更稳，M2 统一调整 |
| 取件码字体 | 低 | 当前用 `monospace`，与参考对象 D-DIN Pro 有差距；引入字体文件需评估包体（+~200KB） |

---

## 6. 真机验证清单（**全部待验证**）

安装 `app-debug.apk` 后：

| # | 项 | 预期 | 状态 |
|---|---|---|---|
| 1 | 桌面出现"设计系统"图标 | 可点击进入 | 待验证 |
| 2 | 色板 5 + 4 个色块 | 与 token 值一致、圆角 6dp | 待验证 |
| 3 | 7 级字号 | 大小递进、无截断 | 待验证 |
| 4 | 四种按钮 | 金底深字、描边、文字、红底 | 待验证 |
| 5 | 取件码 20sp / 28sp | 等宽不跳动 | 待验证 |
| 6 | 渐变数据卡 | 135° 金渐变、深色文字清晰 | 待验证 |
| 7 | 标签 / 列表项 / 空态 / 错误态 / 骨架屏 | 无错位 | 待验证 |
| 8 | 标准对话框 | 圆角、金主按钮 | 待验证 |
| 9 | 切深色 | 背景变暗、文字变亮、**无白底白字** | 待验证 |
| 10 | 旧页面（首页/我的/VIP） | 外观与 M0 一致、无崩溃 | 待验证 |
| 11 | 系统大字（1.3x） | 卡片不截断 | 待验证 |
| 12 | 主链路（短信→卡片→签收） | 不受影响 | 待验证 |

---

## 7. 剩余硬编码统计（M1 不清零，作为基线）

`tools/check_design_tokens.py --all`（仅扫 `res/layout` 与 `res/drawable`）：

| 规则 | 数量 | 说明 |
|---|---|---|
| R1 颜色字面量 | 332 | 布局里的 `"#RRGGBB"` |
| R2 字号字面量 | 242 | `textSize="Nsp"` |
| R3 间距非 token | 517 | margin/padding 的非 token dp |
| R4 圆角越界 | 36 | 不在 6/14/16/99 内 |
| **合计** | **1,127** | 涉及 **82 个文件** |

> 门禁模式（只查 `comp_*` 新组件）= **0 违规**。存量按计划随 M2–M5 逐页清零，M1 不追求清零（验收重点是可复用性，不是数字）。

---

## 8. 回退方法

三种粒度，任选：

```bash
# ① 回到 M1 之前（丢弃 M1 提交，保留 tag 以备查阅）
cd takeit
git checkout master            # master 仍在 044e2bc（M1 前）
# 或强制：git reset --hard 044e2bc

# ② 只丢弃 M1 分支
git branch -D m1-design-system

# ③ 代码回退到 M1 基线（保留分支，用于继续试验）
git checkout m1-stable -- .    # 把工作区内容恢复成 m1-stable
```

**注意**：`m1-stable` 是"构建 + 自动化测试通过"的标记，**不包含真机验证**；若真机发现问题，直接在该 tag 基础上继续提交即可，不要删除它。

---

## 9. 下一阶段建议（M2）

1. **先补真机验证**（§6 的 12 项），特别是第 10 项（旧页面无变化）与第 9 项（深色无白字）。
2. **M2 开工第一件事**：给首页出 1 张静态稿（360dp 宽）确认取件码的层级，再动 `activity_main2.xml`；不要边写边改。
3. **优先做"取件码卡片"组件**：把 `comp_code_display` 升级为 `item_express_card`（含公司标签、地址、时间、多选态），这是首页复用的核心。
4. **暂不引入 ViewBinding**：M2 拆 `MainActivity` 时，新写的容器可以启用，旧代码保持 `findViewById`。
5. **换字体留到 M4**：`monospace` 先顶着，避免在 M2 同时引入包体与许可问题。

---

## 10. 遗留问题（已知、不阻塞）

- `Widget.App.Text.H1` / `Widget.App.Text.BodySecondary` / `Widget.App.SectionHeader` 三个样式暂无引用（供 M2 用，lint 会报 unused）。
- `comp_dialog.xml` 暂未接入 `AppComponents`（当前统一走 `MaterialAlertDialogBuilder`），保留给需要自定义内容区的场景。
- 预览页的按钮组使用真实样式验证，但 `MaterialButton` 的高度依赖 `insetTop/Bottom=0`，在部分 ROM 上可能仍有 2dp 内边距差异，需真机确认。
