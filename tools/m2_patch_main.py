# -*- coding: utf-8 -*-
"""M2 主界面改造：底部三导航 + 分段控件 + 移除广告位。
只改 UI 编排与视图绑定，不碰任何业务方法体（解析/签收/额度/会员/网络）。"""
import io, re, sys

P = r"C:/Users/make/Desktop/文件夹/取件婆婆app/takeit/app/src/main/java/com/sidutech/express/MainActivity.java"
src = io.open(P, encoding="utf-8").read()
orig_len = len(src)
log = []


def replace_method(src, sig, new_body):
    """按方法签名定位，做花括号配对替换整个方法体（含签名行）。"""
    i = src.find(sig)
    if i < 0:
        raise SystemExit("NOT FOUND: " + sig)
    # 找到签名行首缩进
    line_start = src.rfind("\n", 0, i) + 1
    brace = src.find("{", i)
    if brace < 0:
        raise SystemExit("NO BRACE: " + sig)
    depth = 0
    j = brace
    while j < len(src):
        c = src[j]
        if c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                break
        j += 1
    end = j + 1
    return src[:line_start] + new_body.rstrip("\n") + src[end:]


def sub1(src, old, new, tag):
    if old not in src:
        raise SystemExit("MISS: " + tag)
    if src.count(old) != 1:
        raise SystemExit("AMBIGUOUS(%d): %s" % (src.count(old), tag))
    return src.replace(old, new)


# ---------- 1. 导入 ----------
src = sub1(src, "import android.graphics.Color;\n",
           "import android.graphics.Color;\nimport android.graphics.Typeface;\n", "import Typeface")

# ---------- 2. 字段类型与新增字段 ----------
src = sub1(src, "    private ImageButton btnCalendar;", "    private TextView btnCalendar;", "field btnCalendar")
src = sub1(src, "    private ImageButton btnPending;", "    private TextView btnPending;", "field btnPending")
src = sub1(src, "    private ImageButton btnReceived;", "    private TextView btnReceived;", "field btnReceived")

src = sub1(src, """    private String currentView = "";
""", """    private String currentView = "";

    // ===== M2 底部三导航状态 =====
    private static final int TAB_PENDING = 0;
    private static final int TAB_IDENTITY = 1;
    private static final int TAB_ME = 2;
    private static final int REQUEST_ME_TAB = 4001;
    /** 当前真实页面（0 待取 / 1 身份码）；「我的」是独立 Activity，不进此状态 */
    private int currentTab = TAB_PENDING;
    /** 待取页内的分段状态：address_group / received / calendar */
    private String currentSegment = VIEW_ADDRESS_GROUP;
    private View navPending;
    private View navIdentity;
    private View navMe;
    private View segGroup;
    private TextView tvPageTitle;
""", "nav fields")

# ---------- 3. onCreate 取视图 ----------
src = sub1(src,
           """        this.btnReceived = (ImageButton) findViewById(R.id.btn_received);
        this.btnCalendar = (ImageButton) findViewById(R.id.btn_calendar);""",
           """        this.btnReceived = (TextView) findViewById(R.id.seg_received);
        this.btnCalendar = (TextView) findViewById(R.id.seg_calendar);""",
           "onCreate seg")

src = sub1(src,
           """        this.adBannerContainer = (FrameLayout) findViewById(R.id.ad_banner_container);
        this.btnPending = (ImageButton) findViewById(R.id.btn_address_group);""",
           """        // M2：广告位已从 activity_main2 移除，广告 SDK 入口（initBanner）与会员免广告判定保留
        this.btnPending = (TextView) findViewById(R.id.seg_pending);
        this.segGroup = findViewById(R.id.seg_group);
        this.tvPageTitle = findViewById(R.id.tv_page_title);
        setupBottomNav();""",
           "onCreate ad+btnPending")

# 初始化顺序：restoreButtonState 在 setupBottomNav 之前调用，保持可用
# ---------- 4. initViews ----------
src = sub1(src,
           """        this.btnPending = (ImageButton) findViewById(R.id.btn_address_group);
        this.cbSelectAll = (CheckBox) this.bottomActionBar.findViewById(R.id.cb_select_all);""",
           """        this.btnPending = (TextView) findViewById(R.id.seg_pending);
        this.cbSelectAll = (CheckBox) this.bottomActionBar.findViewById(R.id.cb_select_all);""",
           "initViews btnPending")

# ---------- 5. setUpClick：移除顶部按钮绑定 ----------
src = replace_method(src, "    private void setUpClick() {", """    private void setUpClick() {
        // M2：已取 / 日历 已迁到分段控件（见 setupBottomNav），「我的」升级为底部导航，
        // 顶部只保留扫一扫；此处仅保留空态里的两个入口。
        this.btnImport.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m184lambda$setUpClick$27$comsidutechexpressMainActivity(view);
            }
        });
        this.btnFaq.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m185lambda$setUpClick$28$comsidutechexpressMainActivity(view);
            }
        });
    }
""")
log.append("setUpClick")

# ---------- 6. 分段选中态：改写原有按钮选中方法（签名保留，调用点零改动） ----------
src = replace_method(src, "    private void setSelectedButton(", """    private void setSelectedButton(TextView selectedButton) {
        // M2：选中态统一由 applySegmentState 处理，此方法保留以兼容既有调用点
        if (selectedButton == this.btnPending) {
            applySegmentState(VIEW_ADDRESS_GROUP);
        } else if (selectedButton == this.btnReceived) {
            applySegmentState(VIEW_RECEIVED);
        }
    }
""")
log.append("setSelectedButton")

src = replace_method(src, "    private void updateCalendarButtonState(", """    private void updateCalendarButtonState(boolean selected) {
        if (selected) {
            applySegmentState(VIEW_CALENDAR);
        }
    }
""")
log.append("updateCalendarButtonState")

src = replace_method(src, "    private void updatePendingButtonState(", """    private void updatePendingButtonState(boolean selected) {
        if (selected) {
            applySegmentState(VIEW_ADDRESS_GROUP);
        }
    }
""")
log.append("updatePendingButtonState")

src = replace_method(src, "    private void updateReceivedButtonState(", """    private void updateReceivedButtonState(boolean selected) {
        if (selected) {
            applySegmentState(VIEW_RECEIVED);
        }
    }
""")
log.append("updateReceivedButtonState")

src = replace_method(src, "    private void setSelectedButtonForCalendar(", """    private void setSelectedButtonForCalendar() {
        applySegmentState(VIEW_CALENDAR);
    }
""")
log.append("setSelectedButtonForCalendar")

src = replace_method(src, "    private void restoreButtonState(", """    private void restoreButtonState() {
        // M2：原先按 SP(selected_tab) 还原图标选中态，现在由 setupBottomNav 统一还原分段与底栏
        applySegmentState(this.currentSegment);
    }
""")
log.append("restoreButtonState")

src = replace_method(src, "    private void resetAllButtonStates(", """    private void resetAllButtonStates() {
        applySegment(clearOne(this.btnPending), false);
        applySegment(clearOne(this.btnReceived), false);
        applySegment(clearOne(this.btnCalendar), false);
    }

    private TextView clearOne(TextView tv) {
        return tv;
    }
""")
log.append("resetAllButtonStates")

src = replace_method(src, "    private void setupIdentityButton(", """    private void setupIdentityButton() {
        // M2：身份码已升级为底部主导航页，顶部图标入口取消（逻辑入口见 openTab(TAB_IDENTITY)）
    }
""")
log.append("setupIdentityButton")

src = replace_method(src, "    private void initBanner(", """    private void initBanner() {
        // M2：首页广告位已移除（含占位空间）。广告 SDK、AdManager、会员免广告逻辑一律保留，
        // 如需恢复只需在 activity_main2 重新加入容器并把这里改回 findViewBanner。
    }
""")
log.append("initBanner")

# ---------- 7. 广告回调空指针保护（容器已不存在） ----------
src = sub1(src,
           """        public void onAdClosed() {
            MainActivity.this.adBannerContainer.setVisibility(8);
        }""",
           """        public void onAdClosed() {
            if (MainActivity.this.adBannerContainer != null) {
                MainActivity.this.adBannerContainer.setVisibility(8);
            }
        }""",
           "onAdClosed guard")

# ---------- 8. onResume 末尾恢复底栏选中态 ----------
src = sub1(src,
           """    protected void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(this.updateReceiver, new IntentFilter("ACTION_EXPRESS_UPDATE"));""",
           """    protected void onResume() {
        super.onResume();
        // 从「我的」返回时把底栏选中态拉回真实页面
        updateNavSelection(this.currentTab);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.updateReceiver, new IntentFilter("ACTION_EXPRESS_UPDATE"));""",
           "onResume nav")

# ---------- 9. 新增导航方法（插到 showManualAddDialog 之前） ----------
NAV_METHODS = """
    // ===================== M2 底部三导航 =====================

    private void setupBottomNav() {
        this.navPending = findViewById(R.id.nav_pending);
        this.navIdentity = findViewById(R.id.nav_identity);
        this.navMe = findViewById(R.id.nav_me);
        if (this.navPending != null) {
            this.navPending.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    openTab(TAB_PENDING);
                }
            });
        }
        if (this.navIdentity != null) {
            this.navIdentity.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    openTab(TAB_IDENTITY);
                }
            });
        }
        if (this.navMe != null) {
            this.navMe.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    openTab(TAB_ME);
                }
            });
        }
        this.btnPending.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                selectSegment(VIEW_ADDRESS_GROUP);
            }
        });
        this.btnReceived.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                selectSegment(VIEW_RECEIVED);
            }
        });
        this.btnCalendar.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                selectSegment(VIEW_CALENDAR);
            }
        });
        // 视图已由 onCreate 里的 switchToView(getLastView) 建好，这里只同步选中态，避免重复加载
        String last = SharedPreferencesUtil.getLastView(this);
        if (VIEW_IDENTITY.equals(last)) {
            this.currentTab = TAB_IDENTITY;
        } else {
            this.currentTab = TAB_PENDING;
            if (!VIEW_RECEIVED.equals(last) && !VIEW_CALENDAR.equals(last)) {
                this.currentSegment = VIEW_ADDRESS_GROUP;
            } else {
                this.currentSegment = last;
            }
        }
        applyTabChrome();
        updateNavSelection(this.currentTab);
        applySegmentState(this.currentSegment);
    }

    /** 点击底栏 tab */
    private void openTab(int tab) {
        if (tab == TAB_ME) {
            updateNavSelection(TAB_ME);
            openMeTab();
            return;
        }
        if (this.currentTab == tab) {
            // 重复点击当前 tab：不重建页面，只把内容重新前置
            if (tab == TAB_PENDING) {
                switchToView(this.currentSegment);
            } else {
                switchToView(VIEW_IDENTITY);
            }
            return;
        }
        this.currentTab = tab;
        applyTabChrome();
        updateNavSelection(tab);
        if (tab == TAB_IDENTITY) {
            switchToView(VIEW_IDENTITY);
        } else {
            switchToView(this.currentSegment);
            applySegmentState(this.currentSegment);
        }
    }

    /** 待取页内分段切换 */
    private void selectSegment(String viewType) {
        if (viewType == null) {
            viewType = VIEW_ADDRESS_GROUP;
        }
        this.currentSegment = viewType;
        this.currentTab = TAB_PENDING;
        applyTabChrome();
        updateNavSelection(TAB_PENDING);
        applySegmentState(viewType);
        switchToView(viewType);
    }

    /** 顶部标题与分段控件的可见性跟随当前 tab */
    private void applyTabChrome() {
        boolean pending = this.currentTab == TAB_PENDING;
        if (this.segGroup != null) {
            this.segGroup.setVisibility(pending ? View.VISIBLE : View.GONE);
        }
        if (this.tvPageTitle != null) {
            this.tvPageTitle.setText(pending ? "待取快递" : "身份码");
        }
    }

    private void updateNavSelection(int tab) {
        setNavSelected(this.navPending, tab == TAB_PENDING);
        setNavSelected(this.navIdentity, tab == TAB_IDENTITY);
        setNavSelected(this.navMe, tab == TAB_ME);
    }

    private void setNavSelected(View item, boolean selected) {
        if (item == null) {
            return;
        }
        item.setSelected(selected);
        if (item instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) item;
            for (int i = 0; i < group.getChildCount(); i++) {
                group.getChildAt(i).setSelected(selected);
            }
        }
    }

    private void applySegmentState(String viewType) {
        applySegment(this.btnPending, VIEW_ADDRESS_GROUP.equals(viewType));
        applySegment(this.btnReceived, VIEW_RECEIVED.equals(viewType));
        applySegment(this.btnCalendar, VIEW_CALENDAR.equals(viewType));
    }

    private void applySegment(TextView tv, boolean on) {
        if (tv == null) {
            return;
        }
        tv.setSelected(on);
        tv.setTextColor(ContextCompat.getColor(this, on ? R.color.color_text_primary : R.color.color_text_secondary));
        tv.setTypeface(null, on ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void openMeTab() {
        Intent intent = new Intent(this, MeActivity.class);
        intent.putExtra(MeActivity.EXTRA_FROM_MAIN_TAB, true);
        startActivityForResult(intent, REQUEST_ME_TAB);
        overridePendingTransition(0, 0);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_ME_TAB) {
            return;
        }
        int tab = data != null ? data.getIntExtra(MeActivity.EXTRA_RETURN_TAB, this.currentTab) : this.currentTab;
        if (tab != TAB_IDENTITY) {
            tab = TAB_PENDING;
        }
        if (tab != this.currentTab) {
            openTab(tab);
        } else {
            updateNavSelection(this.currentTab);
        }
    }

"""
src = sub1(src, "    private void showManualAddDialog() {", NAV_METHODS + "    private void showManualAddDialog() {", "nav methods")

io.open(P, "w", encoding="utf-8").write(src)
print("patched, +%d chars" % (len(src) - orig_len))
print("methods:", ", ".join(log))
