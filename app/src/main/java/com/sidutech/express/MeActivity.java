package com.sidutech.express;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.internal.view.SupportMenu;
import androidx.fragment.app.FragmentActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.dao.MonthlyQuotaDao;
import com.sidutech.express.enmus.MemberType;
import com.sidutech.express.serverenity.CloseAccountReq;
import com.sidutech.express.serverenity.CloseAccountRes;
import com.sidutech.express.serverenity.GetAccountReq;
import com.sidutech.express.serverenity.GetAccountRes;
import com.sidutech.express.serverenity.WxLoginRes;
import com.sidutech.express.util.AccountConstant;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.EncrUtil;
import com.sidutech.express.util.FileUtils;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.LocalModeManager;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.SharedPreferencesUtil;
import com.sidutech.express.util.StringUtils;
import com.sidutech.express.util.ToastUtil;
import com.sidutech.express.util.URL;
import com.sidutech.express.util.UserIdUtil;
import com.sidutech.express.util.UserInfoUtil;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class MeActivity extends AppCompatActivity implements WeChatLoginManager.LoginCallback {
    private static final int HIGHLIGHT_DURATION = 3000;
    private static final String PREF_INVITE_CODE = "invite_code";
    private static final String PREF_INVITE_VERIFIED = "invite_verified";
    private static final String TAG = "WeChatLogin";
    private TextView btnBecomeSVip;
    private TextView btnLogout;
    private AlertDialog downloadDialog;
    private ValueAnimator highlightAnimator;
    private ImageView ivSettingsArrow;
    private ImageView iv_login;
    private AlertDialog loadingDialog;
    private LocalModeManager.OnLocalModeListener localModeListener;
    private LinearLayout settingsContent;
    private TextView tvDownloadProgress;
    private TextView tvExpiration;
    private TextView tvLoginPrompt;
    private TextView tvUsername;
    private WeChatLoginManager weChatLoginManager;
    private boolean isLoggedIn = false;
    private String username = "Wing";
    private boolean isSettingsExpanded = false;
    private int settingsContentHeight = 0;
    private boolean isAnimating = false;
    private boolean isDownloading = false;

    /** M2：由首页底部导航进入时携带的标记（当前仅用于埋点/口径区分，不改变业务） */
    public static final String EXTRA_FROM_MAIN_TAB = "from_main_tab";
    /** M2：返回首页时告诉 MainActivity 该停在哪个 tab（0 待取 / 1 身份码） */
    public static final String EXTRA_RETURN_TAB = "return_tab";
    /** 「我的」是独立 Activity，用静态字段记住滚动位置，返回时避免从头开始 */
    private static int sLastScrollY = 0;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_me);
        initViews();
        loadUserData(this);
        checkLoginStatus();
        WeChatLoginManager weChatLoginManager = new WeChatLoginManager(this, URL.WECHAT_LOGIN, this);
        this.weChatLoginManager = weChatLoginManager;
        weChatLoginManager.handleWechatResponse(getIntent());
        setClickListeners();
        setupBottomNav();
        applyEntryChrome();
        bindStats();
        // 登录入口已关闭：点头像不再弹登录，改为一次说明性提示
        findViewById(R.id.userInfoSection).setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Toast.makeText(MeActivity.this, "全部功能已免费开放，无需登录", Toast.LENGTH_SHORT).show();
            }
        });
        // 无账号体系：退出登录、注销账户、反馈意见三个入口全部移除
        View logout = findViewById(R.id.btnLogout);
        if (logout != null) {
            logout.setVisibility(View.GONE);
        }
        View deleteAccount = findViewById(R.id.tvDeleteAccount);
        if (deleteAccount != null) {
            deleteAccount.setVisibility(View.GONE);
        }
        View feedback = findViewById(R.id.tvFeedback);
        if (feedback != null) {
            feedback.setVisibility(View.GONE);
        }
        TextView footer = (TextView) findViewById(R.id.tv_footer_version);
        if (footer != null) {
            footer.setText("v" + getVersionName() + " · 用户协议 · 隐私政策");
        }
        restoreScrollPosition();
        "vip".equals(getIntent().getStringExtra("target_tab"));
    }

    // ===================== M2 底部三导航 =====================

    /**
     * 「我的」既是底部导航页，也会被会员页/微信回调等以二级页形式拉起。
     * 作为 tab 时不该出现返回箭头（会让人以为能退出到首页之外）。
     */
    private void applyEntryChrome() {
        boolean fromTab = getIntent().getBooleanExtra(EXTRA_FROM_MAIN_TAB, false);
        View back = findViewById(R.id.btnBack);
        if (back != null) {
            back.setVisibility(fromTab ? View.GONE : View.VISIBLE);
        }
        View title = findViewById(R.id.tv_me_title);
        if (title != null && title.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) title.getLayoutParams();
            lp.setMarginStart((int) getResources().getDimension(fromTab ? R.dimen.page_margin : R.dimen.text_display));
            title.setLayoutParams(lp);
        }
    }

    /**
     * 三格数据条：只读既有 DAO / SP，不新增统计口径。
     * 取不到就显示 "--"，不猜数字。
     */
    private void bindStats() {
        try {
            TextView signed = (TextView) findViewById(R.id.tv_stat_signed);
            if (signed != null) {
                int month = ExpressItemDao.getInstance(getApplicationContext()).getMonthReceivedCount();
                signed.setText(month + " 件");
            }
        } catch (Exception e) {
            Log.e("MeActivity", "读取本月签收失败", e);
        }
        try {
            TextView quota = (TextView) findViewById(R.id.tv_stat_quota);
            if (quota != null) {
                int left = MonthlyQuotaDao.getInstance(this).getRemainingQuota();
                quota.setText(left < 0 ? "不限" : (left + " 次"));
            }
        } catch (Exception e) {
            Log.e("MeActivity", "读取剩余额度失败", e);
        }
        try {
            TextView days = (TextView) findViewById(R.id.tv_stat_days);
            if (days != null) {
                long first = getSharedPreferences("app_prefs", 0).getLong("first_use_time", 0L);
                if (first > 0) {
                    long d = (System.currentTimeMillis() - first) / 86400000L + 1;
                    days.setText(d + " 天");
                } else {
                    days.setText("--");
                }
            }
        } catch (Exception e) {
            Log.e("MeActivity", "计算加入天数失败", e);
        }
    }

    private void setupBottomNav() {
        View navPending = findViewById(R.id.app_nav_pending);
        View navIdentity = findViewById(R.id.app_nav_identity);
        View navMe = findViewById(R.id.app_nav_me);
        setNavSelected(navPending, false);
        setNavSelected(navIdentity, false);
        setNavSelected(navMe, true);
        if (navPending != null) {
            navPending.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    finishToTab(0);
                }
            });
        }
        if (navIdentity != null) {
            navIdentity.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    finishToTab(1);
                }
            });
        }
        if (navMe != null) {
            navMe.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    View scroll = findViewById(R.id.scrollView);
                    if (scroll instanceof ScrollView) {
                        ((ScrollView) scroll).smoothScrollTo(0, 0);
                    }
                }
            });
        }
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

    /**
     * 切回首页的某个 tab。
     * · 从首页底栏进来的：把目标 tab 作为 result 回传，让 MainActivity 直接切页（不重建 Activity）
     * · 从会员页/微信回调等路径进来的：「我的」不在首页之上，需要显式回到 MainActivity，
     *   否则点底栏 待取 只会退回上一层（例如会员页），表现为导航错乱
     */
    private void finishToTab(int tab) {
        if (getIntent().getBooleanExtra(EXTRA_FROM_MAIN_TAB, false)) {
            Intent data = new Intent();
            data.putExtra(EXTRA_RETURN_TAB, tab);
            setResult(RESULT_OK, data);
            finish();
            overridePendingTransition(0, 0);
            return;
        }
        Intent home = new Intent(this, MainActivity.class);
        home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        home.putExtra(EXTRA_RETURN_TAB, tab);
        startActivity(home);
        finish();
        overridePendingTransition(0, 0);
    }

    private void restoreScrollPosition() {
        final View scroll = findViewById(R.id.scrollView);
        if (scroll instanceof ScrollView && sLastScrollY > 0) {
            scroll.post(new Runnable() {
                @Override // java.lang.Runnable
                public final void run() {
                    ((ScrollView) scroll).scrollTo(0, sLastScrollY);
                }
            });
        }
    }

    private void initViews() {
        this.tvUsername = (TextView) findViewById(R.id.tvUsername);
        this.tvLoginPrompt = (TextView) findViewById(R.id.tvLoginPrompt);
        this.btnBecomeSVip = (TextView) findViewById(R.id.btnBecomeSVip);
        this.btnLogout = (TextView) findViewById(R.id.btnLogout);
        this.iv_login = (ImageView) findViewById(R.id.iv_login);
        this.tvExpiration = (TextView) findViewById(R.id.tv_expiration);
        this.settingsContent = (LinearLayout) findViewById(R.id.settings_content);
        this.ivSettingsArrow = (ImageView) findViewById(R.id.iv_settings_arrow);
        final SwitchCompat switchCompat = (SwitchCompat) findViewById(R.id.switch_local_mode);
        switchCompat.setChecked(LocalModeManager.isLocalMode(this));
        findViewById(R.id.item_local_mode).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m228lambda$initViews$0$comsidutechexpressMeActivity(switchCompat, view);
            }
        });
        final boolean[] zArr = {false};
        switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda24
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MeActivity.this.m239lambda$initViews$2$comsidutechexpressMeActivity(zArr, switchCompat, compoundButton, z);
            }
        });
        LocalModeManager.OnLocalModeListener onLocalModeListener = new LocalModeManager.OnLocalModeListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda25
            @Override // com.sidutech.express.util.LocalModeManager.OnLocalModeListener
            public final void onLocalModeBlocked() {
                MeActivity.this.m241lambda$initViews$4$comsidutechexpressMeActivity();
            }
        };
        this.localModeListener = onLocalModeListener;
        LocalModeManager.registerListener(onLocalModeListener);
        ((LinearLayout) findViewById(R.id.settings_header)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda26
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m242lambda$initViews$5$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.item_alarm).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda27
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m243lambda$initViews$6$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.item_correction).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda28
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m244lambda$initViews$7$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.item_address_order).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda29
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m245lambda$initViews$8$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.item_customize).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda30
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m246lambda$initViews$9$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.item_sort).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda31
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m229lambda$initViews$10$comsidutechexpressMeActivity(view);
            }
        });
        this.settingsContent.post(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda32
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m230lambda$initViews$11$comsidutechexpressMeActivity();
            }
        });
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m231lambda$initViews$12$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.userInfoSection).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m232lambda$initViews$13$comsidutechexpressMeActivity(view);
            }
        });
        this.btnBecomeSVip.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m233lambda$initViews$14$comsidutechexpressMeActivity(view);
            }
        });
        this.btnLogout.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m234lambda$initViews$15$comsidutechexpressMeActivity(view);
            }
        });
        ((TextView) findViewById(R.id.tvVersion)).setText(getVersionName());
        findViewById(R.id.tvCheckUpdate).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda19
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m235lambda$initViews$16$comsidutechexpressMeActivity(view);
            }
        });
        ((LinearLayout) findViewById(R.id.widget_item)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m236lambda$initViews$17$comsidutechexpressMeActivity(view);
            }
        });
        ((LinearLayout) findViewById(R.id.tvMemberBenefits)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda21
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m237lambda$initViews$18$comsidutechexpressMeActivity(view);
            }
        });
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.quota_manage_item);
        if (linearLayout != null) {
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda23
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MeActivity.this.m238lambda$initViews$19$comsidutechexpressMeActivity(view);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$initViews$0$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m228lambda$initViews$0$comsidutechexpressMeActivity(SwitchCompat switchCompat, View view) {
        if (false && !this.isLoggedIn) {
            // 登录限制已取消
            Toast.makeText(this, "请先登录后使用本地模式", 0).show();
            switchCompat.setChecked(false);
        } else {
            switchCompat.setChecked(!switchCompat.isChecked());
        }
    }

    /* JADX INFO: renamed from: lambda$initViews$2$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m239lambda$initViews$2$comsidutechexpressMeActivity(final boolean[] zArr, final SwitchCompat switchCompat, CompoundButton compoundButton, boolean z) {
        if (false && !this.isLoggedIn && z) {
            // 登录限制已取消
            Toast.makeText(this, "请先登录后使用本地模式", 0).show();
            zArr[0] = true;
            switchCompat.post(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda33
                @Override // java.lang.Runnable
                public final void run() {
                    MeActivity.lambda$initViews$1(switchCompat, zArr);
                }
            });
        } else {
            if (zArr[0]) {
                zArr[0] = false;
                return;
            }
            LocalModeManager.setLocalMode(this, z);
            if (z) {
                Toast.makeText(this, "本地模式已开启，网络请求将被拦截", 0).show();
            } else {
                Toast.makeText(this, "本地模式已关闭", 0).show();
            }
        }
    }

    static /* synthetic */ void lambda$initViews$1(SwitchCompat switchCompat, boolean[] zArr) {
        switchCompat.setChecked(false);
        zArr[0] = false;
    }

    /* JADX INFO: renamed from: lambda$initViews$4$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m241lambda$initViews$4$comsidutechexpressMeActivity() {
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m240lambda$initViews$3$comsidutechexpressMeActivity();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$initViews$3$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m240lambda$initViews$3$comsidutechexpressMeActivity() {
        Toast.makeText(this, "本地模式网络不可用，请先关闭本地模式", 0).show();
    }

    /* JADX INFO: renamed from: lambda$initViews$5$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m242lambda$initViews$5$comsidutechexpressMeActivity(View view) {
        toggleSettings();
    }

    /* JADX INFO: renamed from: lambda$initViews$6$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m243lambda$initViews$6$comsidutechexpressMeActivity(View view) {
        startActivity(new Intent(this, (Class<?>) AlarmSettingActivity.class));
    }

    /* JADX INFO: renamed from: lambda$initViews$7$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m244lambda$initViews$7$comsidutechexpressMeActivity(View view) {
        startActivity(new Intent(this, (Class<?>) CorrectionRulesActivity.class));
    }

    /* JADX INFO: renamed from: lambda$initViews$8$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m245lambda$initViews$8$comsidutechexpressMeActivity(View view) {
        startActivity(new Intent(this, (Class<?>) AddressOrderActivity.class));
    }

    /* JADX INFO: renamed from: lambda$initViews$9$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m246lambda$initViews$9$comsidutechexpressMeActivity(View view) {
        startActivity(new Intent(this, (Class<?>) CustomizeButtonActivity.class));
    }

    /* JADX INFO: renamed from: lambda$initViews$10$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m229lambda$initViews$10$comsidutechexpressMeActivity(View view) {
        startActivity(new Intent(this, (Class<?>) SortSettingsActivity.class));
    }

    /* JADX INFO: renamed from: lambda$initViews$11$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m230lambda$initViews$11$comsidutechexpressMeActivity() {
        int width = this.settingsContent.getWidth();
        if (width == 0 && (width = this.settingsContent.getLayoutParams().width) <= 0) {
            width = -1;
        }
        this.settingsContent.measure(View.MeasureSpec.makeMeasureSpec(width, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
        this.settingsContentHeight = this.settingsContent.getMeasuredHeight();
    }

    /* JADX INFO: renamed from: lambda$initViews$12$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m231lambda$initViews$12$comsidutechexpressMeActivity(View view) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$initViews$13$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m232lambda$initViews$13$comsidutechexpressMeActivity(View view) {
        if (this.isLoggedIn || LocalModeManager.checkAndNotify(this)) {
            return;
        }
        showLoginDialog();
    }

    /* JADX INFO: renamed from: lambda$initViews$14$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m233lambda$initViews$14$comsidutechexpressMeActivity(View view) {
        if (LocalModeManager.isLocalMode(this)) {
            Toast.makeText(this, "请先关闭本地模式，开启会员后再开启本地模式", 0).show();
        } else if (TextUtils.isEmpty(UserIdUtil.getOpenId(this))) {
            Toast.makeText(this, "请先登录", 0).show();
        } else {
            startActivity(new Intent(this, (Class<?>) VipActivity.class));
        }
    }

    /* JADX INFO: renamed from: lambda$initViews$15$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m234lambda$initViews$15$comsidutechexpressMeActivity(View view) {
        logout();
    }

    /* JADX INFO: renamed from: lambda$initViews$16$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m235lambda$initViews$16$comsidutechexpressMeActivity(View view) {
        if (LocalModeManager.isLocalMode(this)) {
            Toast.makeText(this, "请先关闭本地模式后检查更新", 0).show();
        } else {
            checkVersion();
        }
    }

    /* JADX INFO: renamed from: lambda$initViews$17$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m236lambda$initViews$17$comsidutechexpressMeActivity(View view) {
        if (LocalModeManager.isLocalMode(this)) {
            Toast.makeText(this, "请先关闭本地模式，添加组件完成后再开启本地模式", 0).show();
        } else {
            openWebView(Constant.WIDGET_URL, "桌面小部件");
        }
    }

    /* JADX INFO: renamed from: lambda$initViews$18$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m237lambda$initViews$18$comsidutechexpressMeActivity(View view) {
        openWebView(Constant.memberLevel, "会员权益");
    }

    /* JADX INFO: renamed from: lambda$initViews$19$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m238lambda$initViews$19$comsidutechexpressMeActivity(View view) {
        if (LocalModeManager.checkAndNotify(this)) {
            return;
        }
        startActivity(new Intent(this, (Class<?>) QuotaManageActivity.class));
    }

    private void toggleSettings() {
        if (this.isAnimating) {
            return;
        }
        this.isAnimating = true;
        if (this.isSettingsExpanded) {
            collapseSettings();
        } else {
            expandSettings();
        }
    }

    private void expandSettings() {
        if (this.settingsContentHeight == 0) {
            int width = this.settingsContent.getWidth();
            if (width == 0 && (width = this.settingsContent.getLayoutParams().width) <= 0) {
                width = -1;
            }
            this.settingsContent.measure(View.MeasureSpec.makeMeasureSpec(width, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
            this.settingsContentHeight = this.settingsContent.getMeasuredHeight();
        }
        this.settingsContent.setVisibility(0);
        final ViewGroup.LayoutParams layoutParams = this.settingsContent.getLayoutParams();
        layoutParams.height = 0;
        this.settingsContent.setLayoutParams(layoutParams);
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, this.settingsContentHeight);
        valueAnimatorOfInt.setDuration(250L);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda38
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                MeActivity.this.m227lambda$expandSettings$20$comsidutechexpressMeActivity(layoutParams, valueAnimator);
            }
        });
        valueAnimatorOfInt.addListener(new AnimatorListenerAdapter() { // from class: com.sidutech.express.MeActivity.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                layoutParams.height = -2;
                MeActivity.this.settingsContent.setLayoutParams(layoutParams);
                MeActivity.this.isSettingsExpanded = true;
                MeActivity.this.isAnimating = false;
                MeActivity.this.ivSettingsArrow.animate().rotation(180.0f).setDuration(200L).start();
            }
        });
        valueAnimatorOfInt.start();
    }

    /* JADX INFO: renamed from: lambda$expandSettings$20$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m227lambda$expandSettings$20$comsidutechexpressMeActivity(ViewGroup.LayoutParams layoutParams, ValueAnimator valueAnimator) {
        layoutParams.height = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        this.settingsContent.setLayoutParams(layoutParams);
    }

    private void collapseSettings() {
        final ViewGroup.LayoutParams layoutParams = this.settingsContent.getLayoutParams();
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(this.settingsContent.getHeight(), 0);
        valueAnimatorOfInt.setDuration(250L);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda13
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                MeActivity.this.m221lambda$collapseSettings$21$comsidutechexpressMeActivity(layoutParams, valueAnimator);
            }
        });
        valueAnimatorOfInt.addListener(new AnimatorListenerAdapter() { // from class: com.sidutech.express.MeActivity.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                MeActivity.this.settingsContent.setVisibility(8);
                layoutParams.height = -2;
                MeActivity.this.settingsContent.setLayoutParams(layoutParams);
                MeActivity.this.isSettingsExpanded = false;
                MeActivity.this.isAnimating = false;
                MeActivity.this.ivSettingsArrow.animate().rotation(0.0f).setDuration(200L).start();
            }
        });
        valueAnimatorOfInt.start();
    }

    /* JADX INFO: renamed from: lambda$collapseSettings$21$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m221lambda$collapseSettings$21$comsidutechexpressMeActivity(ViewGroup.LayoutParams layoutParams, ValueAnimator valueAnimator) {
        layoutParams.height = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        this.settingsContent.setLayoutParams(layoutParams);
    }

    private void copyXiaohongshuAccount() {
        final String str = "94125914685";
        ((ClipboardManager) getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("小红书账号", "94125914685"));
        new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m222lambda$copyXiaohongshuAccount$22$comsidutechexpressMeActivity(str);
            }
        }, 500L);
    }

    /* JADX INFO: renamed from: lambda$copyXiaohongshuAccount$22$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m222lambda$copyXiaohongshuAccount$22$comsidutechexpressMeActivity(String str) {
        new AlertDialog.Builder(this).setTitle("复制成功").setMessage("小红书账号 " + str + " 已复制到剪贴板\n\n请打开小红书App，在搜索框中粘贴账号进行关注").setPositiveButton("确定", (DialogInterface.OnClickListener) null).show();
    }

    private void setClickListeners() {
        findViewById(R.id.tvShareApp).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m250lambda$setClickListeners$23$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.tvPrivacyPolicy).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m251lambda$setClickListeners$24$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.xiaohongshu_member_item).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m252lambda$setClickListeners$25$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.tvUserAgreement).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m253lambda$setClickListeners$26$comsidutechexpressMeActivity(view);
            }
        });
        ((LinearLayout) findViewById(R.id.invite_member_item)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m254lambda$setClickListeners$27$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.faq_item).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m255lambda$setClickListeners$28$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.tvDeleteAccount).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m257lambda$setClickListeners$30$comsidutechexpressMeActivity(view);
            }
        });
        findViewById(R.id.tvFeedback).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m258lambda$setClickListeners$31$comsidutechexpressMeActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$23$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m250lambda$setClickListeners$23$comsidutechexpressMeActivity(View view) {
        shareAppToFriend();
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$24$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m251lambda$setClickListeners$24$comsidutechexpressMeActivity(View view) {
        openWebView(Constant.policy, "隐私政策");
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$25$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m252lambda$setClickListeners$25$comsidutechexpressMeActivity(View view) {
        if (LocalModeManager.checkAndNotify(this)) {
            return;
        }
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", Constant.getmember);
        intent.putExtra("title", "小红书活动详情");
        intent.putExtra("show_claim_button", true);
        startActivity(intent);
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$26$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m253lambda$setClickListeners$26$comsidutechexpressMeActivity(View view) {
        openWebView(Constant.agreement, "用户协议");
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$27$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m254lambda$setClickListeners$27$comsidutechexpressMeActivity(View view) {
        if (LocalModeManager.checkAndNotify(this)) {
            return;
        }
        try {
            startActivity(new Intent(this, (Class<?>) InviteActivity.class));
        } catch (Exception e) {
            Toast.makeText(this, "邀请功能暂不可用", 0).show();
            Log.e("MeActivity", "打开邀请页面失败", e);
        }
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$28$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m255lambda$setClickListeners$28$comsidutechexpressMeActivity(View view) {
        openWebView(Constant.FAQ_URL, "常见问题");
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$30$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m257lambda$setClickListeners$30$comsidutechexpressMeActivity(View view) {
        final SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        if (!SessionManager.isLogIn(sharedPreferences)) {
            Toast.makeText(this, "登录后才可以注销", 0).show();
        } else {
            new AlertDialog.Builder(this).setTitle("确认注销账户").setMessage("确定要注销账户吗？此操作不可撤销，所有数据将被删除。").setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    MeActivity.this.m256lambda$setClickListeners$29$comsidutechexpressMeActivity(sharedPreferences, dialogInterface, i);
                }
            }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$29$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m256lambda$setClickListeners$29$comsidutechexpressMeActivity(SharedPreferences sharedPreferences, DialogInterface dialogInterface, int i) {
        String string = sharedPreferences.getString("openid", "");
        CloseAccountReq closeAccountReq = new CloseAccountReq();
        closeAccountReq.setOpenId(string);
        closeAccountReq.setAppId(Constant.appId);
        HttpUtils.asyncPost(URL.CLOSE_USER, JsonUtil.toJson(closeAccountReq), new AnonymousClass3());
    }

    /* JADX INFO: renamed from: com.sidutech.express.MeActivity$3, reason: invalid class name */
    class AnonymousClass3 implements Callback {
        AnonymousClass3() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            Log.i("addCar", "注销失败", e);
            MeActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$3$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass3.this.m263lambda$onFailure$0$comsidutechexpressMeActivity$3(e);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-MeActivity$3, reason: not valid java name */
        /* synthetic */ void m263lambda$onFailure$0$comsidutechexpressMeActivity$3(IOException iOException) {
            Toast.makeText(MeActivity.this, "注销失败: " + iOException.getMessage(), 0).show();
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            if (response.isSuccessful()) {
                String strString = response.body().string();
                Log.i("注销成功", strString);
                final CloseAccountRes closeAccountRes = (CloseAccountRes) JsonUtil.fromJson(strString, CloseAccountRes.class);
                MeActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$3$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        AnonymousClass3.this.m264lambda$onResponse$1$comsidutechexpressMeActivity$3(closeAccountRes);
                    }
                });
            }
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-MeActivity$3, reason: not valid java name */
        /* synthetic */ void m264lambda$onResponse$1$comsidutechexpressMeActivity$3(CloseAccountRes closeAccountRes) {
            if (closeAccountRes.isSuccess()) {
                Toast.makeText(MeActivity.this, "账户已注销", 0).show();
                MeActivity.this.logout();
            } else {
                ToastUtil.show(MeActivity.this, closeAccountRes.getMsg());
            }
        }
    }

    /* JADX INFO: renamed from: lambda$setClickListeners$31$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m258lambda$setClickListeners$31$comsidutechexpressMeActivity(View view) {
        openXiaohongshuActivity();
    }

    private void openXiaohongshuActivity() {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("xhsdiscover://user/67d42105000000000e01f2fc")));
        } catch (Exception unused) {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://www.xiaohongshu.com/user/profile/67d42105000000000e01f2fc?xsec_token=YBeoJWmgo8vVI3z6NJYw7WsPHveATMZB000b0h1HVPV7o%3D&xsec_source=app_share&xhsshare=CopyLink&shareRedId=OD1GNDU2ND42NzUyOTgwNjZIOThKN0xM&apptime=1763094313&share_id=13424eddd42c4794a06bc9ecd24f9022")));
        }
        startActivity(new Intent("android.intent.action.VIEW", Uri.parse("xhsdiscover://user/5cf4841700000000170367b0")));
    }

    private void shareAppToFriend() {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.TEXT", "取取App，告别取快递翻短信\n\n从安卓应用市场搜索“取取”下载(华为，小米，荣耀，oppo，vivo，三星，应用宝)\n\n或者从以下链接下载：https://www.pgyer.com/qujiantixing");
        intent.putExtra("android.intent.extra.SUBJECT", "分享应用");
        startActivity(Intent.createChooser(intent, "分享到"));
    }

    private void showLoadingDialog(String message) {
        dismissLoadingDialog();
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setMessage(message).setCancelable(false).create();
        this.loadingDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    private void dismissLoadingDialog() {
        AlertDialog alertDialog = this.loadingDialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.loadingDialog.dismiss();
    }

    public String getVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "1.0.0";
        }
    }

    private int getVersionCode() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 1;
        }
    }

    private boolean isServerVersionNewer(String serverVersion, String localVersion) {
        if (!TextUtils.isEmpty(serverVersion) && !TextUtils.isEmpty(localVersion)) {
            String[] strArrSplit = serverVersion.split("\\.");
            String[] strArrSplit2 = localVersion.split("\\.");
            int iMax = Math.max(strArrSplit.length, strArrSplit2.length);
            int i = 0;
            while (i < iMax) {
                int part = i < strArrSplit.length ? parsePart(strArrSplit[i]) : 0;
                int part2 = i < strArrSplit2.length ? parsePart(strArrSplit2[i]) : 0;
                if (part > part2) {
                    return true;
                }
                if (part < part2) {
                    return false;
                }
                i++;
            }
        }
        return false;
    }

    private int parsePart(String part) {
        try {
            StringBuilder sb = new StringBuilder();
            for (char c : part.toCharArray()) {
                if (Character.isDigit(c)) {
                    sb.append(c);
                }
            }
            if (sb.length() > 0) {
                return Integer.parseInt(sb.toString());
            }
            return 0;
        } catch (Exception unused) {
            return 0;
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.MeActivity$4, reason: invalid class name */
    class AnonymousClass4 implements Callback {
        AnonymousClass4() {
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-MeActivity$4, reason: not valid java name */
        /* synthetic */ void m265lambda$onFailure$0$comsidutechexpressMeActivity$4(IOException iOException) {
            Toast.makeText(MeActivity.this, "检查更新失败: " + iOException.getMessage(), 0).show();
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            MeActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$4$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass4.this.m265lambda$onFailure$0$comsidutechexpressMeActivity$4(e);
                }
            });
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body() != null ? response.body().string() : "";
            MeActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$4$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass4.this.m266lambda$onResponse$1$comsidutechexpressMeActivity$4(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-MeActivity$4, reason: not valid java name */
        /* synthetic */ void m266lambda$onResponse$1$comsidutechexpressMeActivity$4(String str) {
            MeActivity.this.handleVersionResponse(str);
        }
    }

    private void checkVersion() {
        Toast.makeText(this, "正在检查更新...", 0).show();
        HttpUtils.asyncGet(URL.CHECK_VERSION, new AnonymousClass4());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVersionResponse(String json) {
        boolean zIsServerVersionNewer;
        try {
            JSONObject jSONObject = new JSONObject(json);
            jSONObject.optInt("error_code", -1);
            if (jSONObject.has("data") && !jSONObject.isNull("data")) {
                jSONObject = jSONObject.getJSONObject("data");
            }
            String strOptString = jSONObject.optString("version", jSONObject.optString("versionName", ""));
            int iOptInt = jSONObject.optInt("versionCode", 0);
            String strOptString2 = jSONObject.optString("downloadUrl", jSONObject.optString("url", ""));
            String strOptString3 = jSONObject.optString("updateLog", jSONObject.optString("changelog", "修复了若干问题，优化了体验"));
            boolean zOptBoolean = jSONObject.optBoolean("forceUpdate", false);
            String versionName = getVersionName();
            int versionCode = getVersionCode();
            if (iOptInt <= 0 || versionCode <= 0) {
                zIsServerVersionNewer = isServerVersionNewer(strOptString, versionName);
            } else {
                zIsServerVersionNewer = iOptInt > versionCode;
            }
            if (zIsServerVersionNewer) {
                showUpdateDialog(strOptString, strOptString3, strOptString2, zOptBoolean);
            } else {
                Toast.makeText(this, "当前已是最新版本", 0).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "检查更新失败: 数据解析错误", 0).show();
            e.printStackTrace();
        }
    }

    private void showUpdateDialog(String version, String log, final String downloadUrl, boolean forceUpdate) {
        AlertDialog.Builder cancelable = new AlertDialog.Builder(this).setTitle("发现新版本 " + version).setMessage(log).setCancelable(!forceUpdate);
        cancelable.setPositiveButton("立即更新", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda44
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MeActivity.this.m262lambda$showUpdateDialog$32$comsidutechexpressMeActivity(downloadUrl, dialogInterface, i);
            }
        });
        if (!forceUpdate) {
            cancelable.setNegativeButton("稍后再说", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.dismiss();
                }
            });
        }
        cancelable.show();
    }

    /* JADX INFO: renamed from: lambda$showUpdateDialog$32$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m262lambda$showUpdateDialog$32$comsidutechexpressMeActivity(String str, DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        if (TextUtils.isEmpty(str)) {
            openInMarket();
        } else {
            downloadAndInstallApk(str);
        }
    }

    private void openInMarket() {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=" + getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(this, "未找到应用市场，请手动更新", 0).show();
        }
    }

    private void downloadAndInstallApk(final String downloadUrl) {
        if (this.isDownloading) {
            Toast.makeText(this, "正在下载中，请稍候...", 0).show();
            return;
        }
        this.isDownloading = true;
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_download_progress, (ViewGroup) null);
        this.tvDownloadProgress = (TextView) viewInflate.findViewById(R.id.tvDownloadProgress);
        final ProgressBar progressBar = (ProgressBar) viewInflate.findViewById(R.id.pbDownload);
        AlertDialog.Builder cancelable = new AlertDialog.Builder(this).setView(viewInflate).setCancelable(false);
        if (this.tvDownloadProgress == null) {
            this.tvDownloadProgress = new TextView(this);
        }
        AlertDialog alertDialogCreate = cancelable.create();
        this.downloadDialog = alertDialogCreate;
        alertDialogCreate.show();
        new Thread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda40
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m226lambda$downloadAndInstallApk$37$comsidutechexpressMeActivity(downloadUrl, progressBar);
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$downloadAndInstallApk$37$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m226lambda$downloadAndInstallApk$37$comsidutechexpressMeActivity(String str, final ProgressBar progressBar) {
        try {
            Response responseExecute = new OkHttpClient.Builder().connectTimeout(15L, TimeUnit.SECONDS).readTimeout(60L, TimeUnit.SECONDS).build().newCall(new Request.Builder().url(str).build()).execute();
            if (!responseExecute.isSuccessful() || responseExecute.body() == null) {
                throw new IOException("下载失败: " + responseExecute.code());
            }
            long contentLength = responseExecute.body().contentLength();
            InputStream inputStreamByteStream = responseExecute.body().byteStream();
            final File file = new File(getExternalFilesDir(null), "express_update_" + System.currentTimeMillis() + ".apk");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] bArr = new byte[8192];
            long j = 0;
            long j2 = 0;
            while (true) {
                int i = inputStreamByteStream.read(bArr);
                if (i != -1) {
                    fileOutputStream.write(bArr, 0, i);
                    j += (long) i;
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (contentLength > 0 && jCurrentTimeMillis - j2 > 100) {
                        final int i2 = (int) ((100 * j) / contentLength);
                        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda41
                            @Override // java.lang.Runnable
                            public final void run() {
                                MeActivity.this.m223lambda$downloadAndInstallApk$34$comsidutechexpressMeActivity(progressBar, i2);
                            }
                        });
                        j2 = jCurrentTimeMillis;
                    }
                } else {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    inputStreamByteStream.close();
                    runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda42
                        @Override // java.lang.Runnable
                        public final void run() {
                            MeActivity.this.m224lambda$downloadAndInstallApk$35$comsidutechexpressMeActivity(file);
                        }
                    });
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            final String message = e.getMessage() != null ? e.getMessage() : "下载失败";
            runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda43
                @Override // java.lang.Runnable
                public final void run() {
                    MeActivity.this.m225lambda$downloadAndInstallApk$36$comsidutechexpressMeActivity(message);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$downloadAndInstallApk$34$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m223lambda$downloadAndInstallApk$34$comsidutechexpressMeActivity(ProgressBar progressBar, int i) {
        if (progressBar != null) {
            progressBar.setProgress(i);
        }
        TextView textView = this.tvDownloadProgress;
        if (textView != null) {
            textView.setText("下载中 " + i + "%");
        }
    }

    /* JADX INFO: renamed from: lambda$downloadAndInstallApk$35$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m224lambda$downloadAndInstallApk$35$comsidutechexpressMeActivity(File file) {
        AlertDialog alertDialog = this.downloadDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.downloadDialog.dismiss();
        }
        this.isDownloading = false;
        installApk(file);
    }

    /* JADX INFO: renamed from: lambda$downloadAndInstallApk$36$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m225lambda$downloadAndInstallApk$36$comsidutechexpressMeActivity(String str) {
        AlertDialog alertDialog = this.downloadDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.downloadDialog.dismiss();
        }
        this.isDownloading = false;
        Toast.makeText(this, "下载失败: " + str, 1).show();
        openInMarket();
    }

    private void installApk(File apkFile) {
        if (apkFile == null || !apkFile.exists()) {
            Toast.makeText(this, "安装包不存在", 0).show();
            return;
        }
        Intent intent = new Intent("android.intent.action.VIEW");
        Uri uriForFile = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", apkFile);
        intent.addFlags(1);
        intent.setDataAndType(uriForFile, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    private void showLoginDialog() {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_login, (ViewGroup) null);
        bottomSheetDialog.setContentView(viewInflate);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tvPrivacyPolicyDialog);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.tvUserAgreementDialog);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda34
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m259lambda$showLoginDialog$38$comsidutechexpressMeActivity(view);
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda35
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m260lambda$showLoginDialog$39$comsidutechexpressMeActivity(view);
            }
        });
        Button button = (Button) viewInflate.findViewById(R.id.btnWechatLogin);
        Button button2 = (Button) viewInflate.findViewById(R.id.btnCancel);
        final CheckBox checkBox = (CheckBox) viewInflate.findViewById(R.id.cbAgreement);
        final TextView textView3 = (TextView) viewInflate.findViewById(R.id.tvAgreementPrompt);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda36
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MeActivity.this.m261lambda$showLoginDialog$40$comsidutechexpressMeActivity(checkBox, bottomSheetDialog, textView3, view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda37
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });
        bottomSheetDialog.show();
    }

    /* JADX INFO: renamed from: lambda$showLoginDialog$38$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m259lambda$showLoginDialog$38$comsidutechexpressMeActivity(View view) {
        String str = Constant.policy;
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", str);
        intent.putExtra("title", "隐私政策");
        startActivity(intent);
    }

    /* JADX INFO: renamed from: lambda$showLoginDialog$39$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m260lambda$showLoginDialog$39$comsidutechexpressMeActivity(View view) {
        String str = Constant.agreement;
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", str);
        intent.putExtra("title", "用户协议");
        startActivity(intent);
    }

    /* JADX INFO: renamed from: lambda$showLoginDialog$40$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m261lambda$showLoginDialog$40$comsidutechexpressMeActivity(CheckBox checkBox, BottomSheetDialog bottomSheetDialog, TextView textView, View view) {
        if (checkBox.isChecked()) {
            this.weChatLoginManager.sendWechatAuthRequest();
            bottomSheetDialog.dismiss();
        } else {
            textView.setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logout() {
        this.isLoggedIn = false;
        this.tvUsername.setText("登录");
        this.tvLoginPrompt.setText("登录账号体验更多功能");
        this.tvLoginPrompt.setTextColor(ContextCompat.getColor(this, R.color.black));
        this.tvExpiration.setText("");
        this.btnLogout.setVisibility(8);
        this.iv_login.setImageResource(R.drawable.no_login);
        SharedPreferences.Editor editorEdit = getSharedPreferences("config", 0).edit();
        editorEdit.clear();
        editorEdit.apply();
        File file = new File(getFilesDir(), "user_avatar.jpg");
        if (file.exists()) {
            file.delete();
        }
        Toast.makeText(this, "已退出登录", 0).show();
    }

    @Override // com.sidutech.express.WeChatLoginManager.LoginCallback
    public void onLoginSuccess(final WxLoginRes res) {
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda39
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m249lambda$onLoginSuccess$43$comsidutechexpressMeActivity(res);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onLoginSuccess$43$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m249lambda$onLoginSuccess$43$comsidutechexpressMeActivity(WxLoginRes wxLoginRes) {
        this.username = wxLoginRes.getNickname();
        this.isLoggedIn = true;
        final String avatar = wxLoginRes.getAvatar();
        saveUserState(wxLoginRes);
        new Thread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m248lambda$onLoginSuccess$42$comsidutechexpressMeActivity(avatar);
            }
        }).start();
        Glide.with((FragmentActivity) this).load(avatar).circleCrop().into(this.iv_login);
        this.tvUsername.setText(this.username);
        this.tvLoginPrompt.setText("免费用户");
        this.btnLogout.setVisibility(0);
        this.btnBecomeSVip.setText("立即开通");
        if ("travel".equals(wxLoginRes.getPlanType())) {
            this.tvExpiration.setVisibility(8);
        } else {
            this.tvExpiration.setVisibility(0);
            this.tvExpiration.setText("有效期至:" + wxLoginRes.getEndDate());
        }
        remoteLoadRule();
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: saveAvatarToLocal, reason: merged with bridge method [inline-methods] */
    public void m248lambda$onLoginSuccess$42$comsidutechexpressMeActivity(String avatarUrl) {
        try {
            FileUtils.copy(Glide.with((FragmentActivity) this).asFile().load(avatarUrl).submit().get(), new File(getFilesDir(), "user_avatar.jpg"));
        } catch (Exception e) {
            Log.e(TAG, "保存头像失败", e);
        }
    }

    private void saveUserState(WxLoginRes res) {
        SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putBoolean("is_logged_in", true);
        String strEncrypt = EncrUtil.encrypt(res.getEndDate(), Constant.secretKey);
        editorEdit.putString("openid", res.getOpenId());
        editorEdit.putString("nickname", res.getNickname());
        editorEdit.putString("avatar_url", res.getAvatar());
        editorEdit.putString("end_date", strEncrypt);
        editorEdit.putString(AccountConstant.play_type, res.getPlanType());
        editorEdit.putString(AccountConstant.ext, res.getMemberExt());
        SessionManager.setLogin(sharedPreferences, true);
        editorEdit.apply();
    }

    private void checkLoginStatus() {
        SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        boolean zIsLogIn = SessionManager.isLogIn(sharedPreferences);
        this.isLoggedIn = zIsLogIn;
        if (zIsLogIn) {
            this.username = sharedPreferences.getString("nickname", "用户");
            String string = sharedPreferences.getString("avatar_url", "");
            String string2 = sharedPreferences.getString("end_date", "");
            String string3 = sharedPreferences.getString("secretKey", "");
            this.tvUsername.setText(this.username);
            this.btnLogout.setVisibility(0);
            this.btnBecomeSVip.setText("立即开通");
            if (!string.isEmpty()) {
                Glide.with((FragmentActivity) this).load(string).circleCrop().into(this.iv_login);
            }
            if (string2.isEmpty() || string2.isEmpty()) {
                return;
            }
            updateUserUI(sharedPreferences.getString(AccountConstant.play_type, ""), EncrUtil.decrypt(string2, string3), sharedPreferences.getString(AccountConstant.ext, ""));
            return;
        }
        this.tvExpiration.setVisibility(8);
    }

    private void remoteLoadRule() {
        SharedPreferences sharedPreferences = getSharedPreferences("remote", 0);
        if (sharedPreferences.getBoolean("first_login", true)) {
            SharedPreferencesUtil.syncAllRulesFromRemote(this);
            sharedPreferences.edit().putBoolean("first_login", false).apply();
        }
    }

    private void updateUserUI(String planType, String endDate, String memberExt) {
        if ("travel".equals(planType) || StringUtils.isEmpty(planType)) {
            this.tvLoginPrompt.setText("免费用户");
            this.tvExpiration.setVisibility(8);
            this.tvExpiration.setText("");
            return;
        }
        OutPutUtil.writeLogToFile(this, "planType--B" + planType);
        this.tvLoginPrompt.setText("vip用户");
        this.tvExpiration.setVisibility(0);
        this.tvExpiration.setText("有效期至:" + endDate);
        this.tvLoginPrompt.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
        if (MemberType.PRO_TRAVEL.getCode().equals(planType)) {
            this.tvLoginPrompt.setText("7天畅享会员试用");
        }
        if (MemberType.PRO_MONTH.getCode().equals(planType) || MemberType.PRO_YEAR.getCode().equals(planType) || MemberType.PRO_M_YEAR.getCode().equals(planType)) {
            this.tvLoginPrompt.setText("畅享会员");
        }
        if (MemberType.PRO_M_YEAR.getCode().equals(planType)) {
            this.tvLoginPrompt.setText("畅享会员");
            UserInfoUtil.isEndDateValid(this);
        }
        if (MemberType.ULTRA_YEAR.getCode().equals(planType)) {
            this.tvLoginPrompt.setText(MemberType.ULTRA_YEAR.getType());
            if (!UserInfoUtil.isEndDateValid(this)) {
                this.tvLoginPrompt.setText("会员已过期");
                this.tvLoginPrompt.setTextColor(SupportMenu.CATEGORY_MASK);
            }
        }
        if (MemberType.ULTRA_FOREVER.getCode().equals(planType)) {
            this.tvLoginPrompt.setText(MemberType.ULTRA_FOREVER.getType());
            if (!UserInfoUtil.isEndDateValid(this)) {
                this.tvLoginPrompt.setText("会员已过期");
                this.tvLoginPrompt.setTextColor(SupportMenu.CATEGORY_MASK);
            }
        }
        if (MemberType.ULTRA_MONTH.getCode().equals(planType)) {
            this.tvLoginPrompt.setText(MemberType.ULTRA_MONTH.getType());
            if (UserInfoUtil.isEndDateValid(this)) {
                return;
            }
            this.tvLoginPrompt.setText("会员已过期");
            this.tvLoginPrompt.setTextColor(SupportMenu.CATEGORY_MASK);
        }
    }

    /* JADX INFO: renamed from: lambda$onLoginFailure$44$com-sidutech-express-MeActivity, reason: not valid java name */
    /* synthetic */ void m247lambda$onLoginFailure$44$comsidutechexpressMeActivity(String str) {
        Toast.makeText(this, str, 0).show();
    }

    @Override // com.sidutech.express.WeChatLoginManager.LoginCallback
    public void onLoginFailure(final String errorMessage) {
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$$ExternalSyntheticLambda22
            @Override // java.lang.Runnable
            public final void run() {
                MeActivity.this.m247lambda$onLoginFailure$44$comsidutechexpressMeActivity(errorMessage);
            }
        });
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        checkLoginStatus();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        View scroll = findViewById(R.id.scrollView);
        if (scroll instanceof ScrollView) {
            sLastScrollY = ((ScrollView) scroll).getScrollY();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        WeChatLoginManager weChatLoginManager = this.weChatLoginManager;
        if (weChatLoginManager != null) {
            weChatLoginManager.handleWechatResponse(intent);
        }
        if (intent.getBooleanExtra("REFRESH_VIP_DATA", false)) {
            loadUserData(this);
        }
        checkLoginStatus();
    }

    private void loadUserData(Context context) {
        if (SessionManager.isLogIn(getSharedPreferences("config", 0))) {
            GetAccountReq getAccountReq = new GetAccountReq();
            getAccountReq.setAppId(Constant.appId);
            getAccountReq.setOpenId(UserIdUtil.getOpenId(context));
            HttpUtils.asyncPost(URL.GET_ACCOUNT, JsonUtil.toJson(getAccountReq), new AnonymousClass5(context));
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.MeActivity$5, reason: invalid class name */
    class AnonymousClass5 implements Callback {
        final /* synthetic */ Context val$context;

        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
        }

        AnonymousClass5(final Context val$context) {
            this.val$context = val$context;
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            if (response.isSuccessful()) {
                try {
                    final GetAccountRes getAccountRes = (GetAccountRes) JsonUtil.fromJson(response.body().string(), GetAccountRes.class);
                    if (getAccountRes.isSuccess()) {
                        MeActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MeActivity$5$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                AnonymousClass5.this.m267lambda$onResponse$0$comsidutechexpressMeActivity$5(getAccountRes);
                            }
                        });
                    }
                } catch (Exception e) {
                    OutPutUtil.writeLogToFile(this.val$context, "load加载数据异常: " + e.getMessage());
                    Log.e("meFragment", "JSON解析错误: " + e.getMessage(), e);
                }
            }
        }

        /* JADX INFO: renamed from: lambda$onResponse$0$com-sidutech-express-MeActivity$5, reason: not valid java name */
        /* synthetic */ void m267lambda$onResponse$0$comsidutechexpressMeActivity$5(GetAccountRes getAccountRes) {
            MeActivity.this.saveUserEndDate(getAccountRes);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveUserEndDate(GetAccountRes res) {
        SharedPreferences.Editor editorEdit = getSharedPreferences("config", 0).edit();
        editorEdit.putString("end_date", EncrUtil.encrypt(res.getEndDate(), Constant.secretKey));
        editorEdit.putString(AccountConstant.play_type, res.getPlanType());
        editorEdit.putString(AccountConstant.ext, res.getExt());
        editorEdit.apply();
        updateUserUI(res.getPlanType(), res.getEndDate(), res.getExt());
    }

    private boolean isWidgetActive() {
        int[] appWidgetIds = AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this, (Class<?>) ExpressWidgetProvider.class));
        return appWidgetIds != null && appWidgetIds.length > 0;
    }

    private void requestAddWidget() {
        try {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
            ComponentName componentName = new ComponentName(this, (Class<?>) ExpressWidgetProvider.class);
            if (!appWidgetManager.isRequestPinAppWidgetSupported()) {
                Toast.makeText(this, "您的设备不支持添加桌面组件", 0).show();
            } else {
                appWidgetManager.requestPinAppWidget(componentName, null, null);
            }
        } catch (Exception e) {
            Log.e("MeActivity", "添加桌面组件失败", e);
            showWidgetAddGuide();
        }
    }

    private void showWidgetAddGuide() {
        new AlertDialog.Builder(this).setTitle("添加桌面组件").setMessage("请长按桌面空白处，选择\"小部件\"，找到\"取件提醒\"添加到桌面").setPositiveButton("知道了", (DialogInterface.OnClickListener) null).show();
    }

    private void openWebView(String url, String title) {
        if (LocalModeManager.checkAndNotify(this)) {
            return;
        }
        try {
            Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
            intent.putExtra("url", url);
            intent.putExtra("title", title);
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Log.e("MeActivity", "WebViewActivity not found: " + e.getMessage());
            Toast.makeText(this, "网页功能暂不可用", 0).show();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        LocalModeManager.unregisterListener(this.localModeListener);
    }
}
