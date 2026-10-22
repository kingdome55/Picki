# M7 交付报告 · 日历主题化 + 二级页/弹窗全局主题适配

> 提交：`bbf0c62`（日历）→ `b6aaed2`（弹窗/二级页/开关）
> 基线：`c6b7cbd`
> **Debug / Release 构建通过，13 项单测通过，token 门禁 0 违规；真机未验证**

---

## 一、这轮最重要的一个发现

**41 处弹窗一直没被主题管到。**

项目的 `AppTheme` 里只配了 `materialAlertDialogTheme`（Material 弹窗），但代码里 41 处用的是 **`androidx.appcompat.app.AlertDialog.Builder`**，它读的是另一个属性 `alertDialogTheme` —— 没配，所以全部走系统默认样式：直角、系统蓝按钮、默认字号。

这才是"弹窗跟 App 不像一家人"的根因。加一行配置 + 一个 ThemeOverlay 后，**41 个弹窗全部变成 16dp 圆角 + 品牌金按钮，没有改一行 Java**。

```xml
<item name="alertDialogTheme">@style/AppTheme.AppCompatDialog</item>
```

---

## 二、日历模块（已完成）

| 项 | 改前 | 改后 |
|---|---|---|
| 选中日期 | `#007aff` 蓝圆 + **白字** | 品牌金圆 + 近黑字 |
| 今天（未选中） | 与普通日无差别 | 金色细环 + 深金字 |
| 日期格底 | 每格白底，把卡片切碎 | 透明 |
| 待取圆点 | 红 | 品牌金（已取仍绿） |
| 空态文字 / 分割线 | `R.color.grey` / `#e0e0e0` | `color_text_tertiary` / `color_divider` |

业务未动：月份切换、日期点击、登录校验、查询口径。

## 三、弹窗与浮层（P0）

| 项 | 处理 |
|---|---|
| 41 处裸 AlertDialog | **主题层统一接管**（圆角 16dp、品牌金按钮、主/次文字色、80% 最小宽度） |
| `dialog_login` | 3 处硬编码清零（链接蓝 `#1e88e5` → `brand_700`，错误红 → `color_danger`） |
| `dialog_download_progress` | 进度条 `#1e88e5` → `brand_700`，文字色接 token |
| `dialog_correction` / `dialog_correction_company` / `dialog_manual_add` | 红色提示 → `color_danger` |
| `dialog_time_picker` / `dialog_add_rule` | 已无硬编码，圆角统一 16dp |
| `dialog_agreement` | 上一轮已重做（金主按钮 + 幽灵次按钮），作为范本 |

## 四、二级页（P1–P3）

**做法**：把早期遗留的"旧色板别名"整体指向语义 token —— 一处改，所有引用它的页面同时生效，零结构风险。

| 旧资源 | 现在指向 |
|---|---|
| `ios_background` | `color_bg` |
| `ios_card_background` | `color_surface` |
| `ios_blue` / `#007aff` / `#1e88e5` / `#0066cc` / `#1a4d8c` | `brand_700` |
| `text_primary` / `ios_text_primary` / `#212121` / `#1c2c3c` / `#0d1c2c` / `#27496e` | `color_text_primary` |
| `text_secondary` / `ios_text_secondary` | `color_text_secondary` |
| `divider_gray` / `#e5e5ea` / `#e0e0e0` / `#d5e3f2` | `color_divider` |
| `green` / `wechat_green` / `#4caf50` / `#09bb07` | `color_success` |
| `grey` / `disabled_gray` / `#999999` | `color_text_tertiary` / `color_text_disabled` |

覆盖面（19 个布局）：设置菜单、提醒设置、纠错规则、取件码排序、站点排序、自定义按钮、VIP、额度、邀请、小部件配置、WebView、反馈 + 7 个弹窗。

- 卡片圆角：8～19dp 全部统一为 `@dimen/radius_card`
- `activity_quota_manage` 9 处深蓝文字清零；`activity_widget_config` 4 处、`activity_invite` 1 处、`activity_webview` 1 处清零
- **开关**：新增 `switch_track` / `switch_thumb` 选择器，本地模式与自定义按钮两处 `SwitchCompat` 从系统绿改成**品牌金**

## 五、硬编码治理

| 阶段 | 存量 |
|---|---|
| M1 基线 | 1,127 |
| M5 后 | 809 |
| **本轮后** | **645**（色 **56** / 字号 188 / 间距 365 / 圆角 36） |

## 六、没做的（要说清）

1. **页面骨架未统一**。方案里提的 `comp_page_shell` 没做——6 个设置页仍是各自手写的标题栏（56dp 卡片式），只是颜色和圆角统一了。**结构上还看得出是不同年代写的**。
2. **列表行仍是 4 套实现**（`item_setting` / `list_item_settings` / `item_day_setting` / 各页自建），只统一了视觉参数。
3. **保存/失败反馈仍是各页自己 Toast**，没有收敛到统一入口。
4. **危险操作二次确认**没有统一走 `AppDialogs`（工厂类没建）。

原因：这四项都是"改结构 + 动 Java"，在无真机的情况下一次全铺风险太高。颜色/圆角这类**零逻辑风险**的先全做完，结构收敛留到能真机验证时。

## 七、真机待验（重点看这几处）

1. **任意确认框**（额度不足/退出登录/注销账户/应用未安装）：圆角是否正常、按钮是否金色、有没有出现"圆角外一圈白底"
2. 日历：点日期是否金色实心圆且数字清楚；今天未选中时是否是细环
3. 设置类页面：卡片圆角是否一致、旧蓝色是否彻底消失
4. 开关：本地模式开关打开是否为金色轨道
5. 额度页：深蓝文字是否已被替换
6. Windows/Android 两种导航方式下弹窗是否被键盘顶变形（`dialog_manual_add`）

## 八、回退

```bash
git revert b6aaed2 bbf0c62     # 撤销本轮
git checkout c6b7cbd           # 回到 M6 完成态
```
