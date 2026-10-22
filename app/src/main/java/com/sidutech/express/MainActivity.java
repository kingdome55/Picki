package com.sidutech.express;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import cn.pickup.launcher.Destination;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.adapter.AddressGroupAdapter;
import com.sidutech.express.adapter.DateGroupAdapter;
import com.sidutech.express.adapter.PendingExpressAdapter;
import com.sidutech.express.adapter.ReceivedGroupedAdapter;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.dao.MonthlyQuotaDao;
import com.sidutech.express.dao.PunchRecordDao;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.enity.AddressGroup;
import com.sidutech.express.enity.DateGroup;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.enmus.MemberType;
import com.sidutech.express.heart.AlarmService;
import com.sidutech.express.heart.ExpressUtil;
import com.sidutech.express.manager.AdManager;
import com.sidutech.express.manager.CalendarManager;
import com.sidutech.express.manager.SelfMarkManager;
import com.sidutech.express.serverenity.SignCountReq;
import com.sidutech.express.serverenity.SignCountRes;
import com.sidutech.express.serverenity.WxLoginRes;
import com.sidutech.express.util.AgreementUtil;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.IdentityCodeHelper;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.OrderUtil;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.ScanHelper;
import com.sidutech.express.util.ShareHelper;
import com.sidutech.express.util.SharedPreferencesUtil;
import com.sidutech.express.util.SignHelper;
import com.sidutech.express.util.SmsPermissionHelper;
import com.sidutech.express.util.StringUtils;
import com.sidutech.express.util.URL;
import com.sidutech.express.util.UserIdUtil;
import com.sidutech.express.util.UserInfoUtil;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class MainActivity extends AppCompatActivity {
    private static final String CAINIAO_PACKAGE = "com.cainiao.wireless";
    private static final String PDD_PACKAGE = "com.xunmeng.pinduoduo";
    private static final String PREF_LAST_VIP_PROMPT = "last_vip_prompt";
    private static final String PREF_LAST_VIP_WARNING_DATE = "last_vip_warning_date";
    private static final String SELF_MARK_CALENDAR = "self_mark_calendar";
    private static final int SMS_READ_PERMISSION_CODE = 200;
    private static final String TAOBAO_PACKAGE = "com.taobao.taobao";
    private static final String VIEW_ADDRESS_GROUP = "address_group";
    private static final String VIEW_CALENDAR = "calendar";
    private static final String VIEW_GROUPED = "grouped";
    private static final String VIEW_IDENTITY = "identity";
    private static final String VIEW_RECEIVED = "received";
    private static final int VIP_CHECK_DELAY = 500;
    private static final String WECHAT_PACKAGE = "com.tencent.mm";
    private FrameLayout adBannerContainer;
    private AdManager adManager;
    private AddressGroupAdapter addressGroupAdapter;
    private View bottomActionBar;
    private TextView btnCalendar;
    private Button btnConfirmSign;
    private TextView btnFaq;
    private Button btnImport;
    private ImageButton btnManualAdd;
    private TextView btnPending;
    private TextView btnReceived;
    private CalendarManager calendarManager;
    private CheckBox cbSelectAll;
    private FrameLayout contentContainer;
    private DateGroupAdapter dateGroupAdapter;
    private ExpressItemDao expressItemDao;
    private IdentityCodeHelper identityCodeHelper;
    private PopupWindow identityPopupWindow;
    private PendingExpressAdapter pendingAdapter;
    private SharedPreferences preferences;
    private PunchRecordDao punchRecordDao;
    private RecyclerView rvAddressGroup;
    private RecyclerView rvDateGroup;
    private RecyclerView rvReceived;
    private ScanHelper scanHelper;
    private PopupWindow scanPopupWindow;
    private SelfMarkManager selfMarkManager;
    private ShareHelper shareHelper;
    private TextView tvSelectAll;
    private TextView txtEmpty;
    private List<DateGroup> dateGroups = new ArrayList();
    private List<AddressGroup> addressGroups = new ArrayList();
    private boolean isWaitingForPermissionResult = false;
    private String currentView = "";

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
    private View summaryCard;
    private TextView tvSummaryPending;
    private TextView tvSummaryMonth;
    private TextView btnSignAll;
    /** 列表滚动位置记忆：tab 间来回切换时不让列表跳回顶部 */
    private final java.util.Map<String, Integer> scrollMemo = new java.util.HashMap<>();
    private BroadcastReceiver updateReceiver = new BroadcastReceiver() { // from class: com.sidutech.express.MainActivity.12
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            MainActivity.this.loadDataFromDb();
            MainActivity.this.loadPendingData();
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: showScanOptionsPopup, reason: merged with bridge method [inline-methods] */
    public void m188lambda$setupScanButton$3$comsidutechexpressMainActivity(View anchorView) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(ContextCompat.getDrawable(this, R.drawable.popup_background));
        TextView textViewCreateScanOption = createScanOption("微信扫码", 0);
        TextView textViewCreateScanOption2 = createScanOption("拼多多扫码", 0);
        TextView textViewCreateScanOption3 = createScanOption("淘宝扫码", 0);
        textViewCreateScanOption.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda44
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m202lambda$showScanOptionsPopup$0$comsidutechexpressMainActivity(view);
            }
        });
        textViewCreateScanOption2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda55
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m203lambda$showScanOptionsPopup$1$comsidutechexpressMainActivity(view);
            }
        });
        textViewCreateScanOption3.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda62
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m204lambda$showScanOptionsPopup$2$comsidutechexpressMainActivity(view);
            }
        });
        linearLayout.addView(textViewCreateScanOption);
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, 1));
        view.setBackgroundColor(ContextCompat.getColor(this, R.color.divider_gray));
        linearLayout.addView(view);
        linearLayout.addView(textViewCreateScanOption2);
        View view2 = new View(this);
        view2.setLayoutParams(new LinearLayout.LayoutParams(-1, 1));
        view2.setBackgroundColor(ContextCompat.getColor(this, R.color.divider_gray));
        linearLayout.addView(view2);
        linearLayout.addView(textViewCreateScanOption3);
        PopupWindow popupWindow = new PopupWindow((View) linearLayout, -2, -2, true);
        this.scanPopupWindow = popupWindow;
        popupWindow.setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.popup_background));
        this.scanPopupWindow.setElevation(8.0f);
        this.scanPopupWindow.setAnimationStyle(R.style.PopupAnimation);
        anchorView.getLocationOnScreen(new int[2]);
        this.scanPopupWindow.showAsDropDown(anchorView, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$showScanOptionsPopup$0$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m202lambda$showScanOptionsPopup$0$comsidutechexpressMainActivity(View view) {
        this.scanHelper.openWechatScan();
        this.scanPopupWindow.dismiss();
    }

    /* JADX INFO: renamed from: lambda$showScanOptionsPopup$1$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m203lambda$showScanOptionsPopup$1$comsidutechexpressMainActivity(View view) {
        this.scanHelper.openPddScan();
        this.scanPopupWindow.dismiss();
    }

    /* JADX INFO: renamed from: lambda$showScanOptionsPopup$2$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m204lambda$showScanOptionsPopup$2$comsidutechexpressMainActivity(View view) {
        this.scanHelper.openTaobaoScan();
        this.scanPopupWindow.dismiss();
    }

    private TextView createScanOption(String text, int iconRes) {
        Drawable drawable;
        TextView textView = new TextView(this);
        textView.setLayoutParams(new LinearLayout.LayoutParams(dip2px(120.0f), dip2px(48.0f)));
        textView.setText(text);
        textView.setTextSize(14.0f);
        textView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        textView.setGravity(16);
        textView.setPadding(dip2px(16.0f), 0, dip2px(16.0f), 0);
        if (iconRes != 0 && (drawable = ContextCompat.getDrawable(this, iconRes)) != null) {
            drawable.setBounds(0, 0, dip2px(20.0f), dip2px(20.0f));
            textView.setCompoundDrawables(drawable, null, null, null);
            textView.setCompoundDrawablePadding(dip2px(8.0f));
        }
        textView.setBackground(ContextCompat.getDrawable(this, R.drawable.scan_option_selector));
        return textView;
    }

    private void setupScanButton() {
        ((ImageButton) findViewById(R.id.btn_scan)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda37
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m188lambda$setupScanButton$3$comsidutechexpressMainActivity(view);
            }
        });
    }

    /**
     * 原为个推自定义事件上报（"expressStart"）。M0 移除个推依赖，保留空实现占位。
     */
    public void onClick() {
        // TODO(M1): 接入统计 SDK 后在此上报 expressStart 事件
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        onClick();
        setContentView(R.layout.activity_main2);
        this.btnReceived = (TextView) findViewById(R.id.seg_received);
        this.btnCalendar = (TextView) findViewById(R.id.seg_calendar);
        this.txtEmpty = (TextView) findViewById(R.id.txt_empty);
        this.contentContainer = (FrameLayout) findViewById(R.id.content_container);
        this.btnImport = (Button) findViewById(R.id.btn_import);
        this.btnFaq = (TextView) findViewById(R.id.btn_faq);
        this.bottomActionBar = findViewById(R.id.bottom_action_bar);
        this.preferences = getSharedPreferences("config", 0);
        initViews();
        this.scanHelper = new ScanHelper(this);
        this.identityCodeHelper = new IdentityCodeHelper(this);
        setUpClick();
        this.expressItemDao = ExpressItemDao.getInstance(getApplicationContext());
        this.punchRecordDao = PunchRecordDao.getInstance(getApplicationContext());
        startAlarmService();
        switchToView(SharedPreferencesUtil.getLastView(this));
        setupIdentityButton();
        setupScanButton();
        // M2：广告位已从 activity_main2 移除，广告 SDK 入口（initBanner）与会员免广告判定保留
        this.btnPending = (TextView) findViewById(R.id.seg_pending);
        this.segGroup = findViewById(R.id.seg_group);
        this.tvPageTitle = findViewById(R.id.tv_page_title);
        this.summaryCard = findViewById(R.id.summary_card);
        this.tvSummaryPending = (TextView) findViewById(R.id.tv_summary_pending);
        this.tvSummaryMonth = (TextView) findViewById(R.id.tv_summary_month);
        this.btnSignAll = (TextView) findViewById(R.id.btn_sign_all);
        if (this.btnSignAll != null) {
            this.btnSignAll.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    // 复用既有链路：全选 → confirmSignSelected（内含未登录/会员/额度校验）
                    selectAllItems(true);
                    confirmSignSelected();
                }
            });
        }
        setupBottomNav();
        this.cbSelectAll = (CheckBox) this.bottomActionBar.findViewById(R.id.cb_select_all);
        Button button = (Button) this.bottomActionBar.findViewById(R.id.btn_confirm_sign);
        this.btnConfirmSign = button;
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda39
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m172lambda$onCreate$4$comsidutechexpressMainActivity(view);
            }
        });
        this.cbSelectAll.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda40
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m173lambda$onCreate$5$comsidutechexpressMainActivity(compoundButton, z);
            }
        });
        restoreButtonState();
        // M2：分段按钮的点击统一在 setupBottomNav 里绑定（旧图标按钮监听已移除，避免覆盖）
        this.calendarManager = new CalendarManager(this, this.expressItemDao, new CalendarManager.CalendarListener() { // from class: com.sidutech.express.MainActivity.1
            @Override // com.sidutech.express.manager.CalendarManager.CalendarListener
            public void onCalendarViewCreated(View calendarView) {
            }

            @Override // com.sidutech.express.manager.CalendarManager.CalendarListener
            public void onMonthChanged() {
            }
        });
        this.selfMarkManager = new SelfMarkManager(this, this.punchRecordDao, new SelfMarkManager.CalendarListener() { // from class: com.sidutech.express.MainActivity.2
            @Override // com.sidutech.express.manager.SelfMarkManager.CalendarListener
            public void onCalendarViewCreated(View calendarView) {
            }

            @Override // com.sidutech.express.manager.SelfMarkManager.CalendarListener
            public void onMonthChanged() {
            }

            @Override // com.sidutech.express.manager.SelfMarkManager.CalendarListener
            public void onPunchSuccess() {
            }
        });
        ImageButton imageButton = (ImageButton) this.bottomActionBar.findViewById(R.id.btn_manual_add);
        this.btnManualAdd = imageButton;
        imageButton.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda45
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m171lambda$onCreate$12$comsidutechexpressMainActivity(view);
            }
        });
        this.shareHelper = new ShareHelper(this);
    }

    /* JADX INFO: renamed from: lambda$onCreate$4$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m172lambda$onCreate$4$comsidutechexpressMainActivity(View view) {
        confirmSignSelected();
    }

    /* JADX INFO: renamed from: lambda$onCreate$5$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m173lambda$onCreate$5$comsidutechexpressMainActivity(CompoundButton compoundButton, boolean z) {
        selectAllItems(z);
    }

    /* JADX INFO: renamed from: lambda$onCreate$7$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m175lambda$onCreate$7$comsidutechexpressMainActivity(View view) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(100L).withEndAction(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda56
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m174lambda$onCreate$6$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$onCreate$6$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m174lambda$onCreate$6$comsidutechexpressMainActivity() {
        switchToView(VIEW_ADDRESS_GROUP);
        setSelectedButton(this.btnPending);
        updatePendingButtonState(true);
        updateCalendarButtonState(false);
        updateReceivedButtonState(false);
    }

    /* JADX INFO: renamed from: lambda$onCreate$9$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m177lambda$onCreate$9$comsidutechexpressMainActivity(View view) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(100L).withEndAction(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda53
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m176lambda$onCreate$8$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$onCreate$8$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m176lambda$onCreate$8$comsidutechexpressMainActivity() {
        switchToView("received");
        setSelectedButton(this.btnReceived);
        updateReceivedButtonState(true);
        updateCalendarButtonState(false);
        updatePendingButtonState(false);
    }

    /* JADX INFO: renamed from: lambda$onCreate$11$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m170lambda$onCreate$11$comsidutechexpressMainActivity(View view) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(100L).withEndAction(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m169lambda$onCreate$10$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$onCreate$10$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m169lambda$onCreate$10$comsidutechexpressMainActivity() {
        resetAllButtonStates();
        switchToView(VIEW_CALENDAR);
        updateCalendarButtonState(true);
        updateReceivedButtonState(false);
        updatePendingButtonState(false);
        setSelectedButtonForCalendar();
    }

    /* JADX INFO: renamed from: lambda$onCreate$12$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m171lambda$onCreate$12$comsidutechexpressMainActivity(View view) {
        showManualAddDialog();
    }

    private int dip2px(float dpValue) {
        return (int) ((dpValue * getResources().getDisplayMetrics().density) + 0.5f);
    }

    private void initBanner() {
        // M2：首页广告位已移除（含占位空间）。广告 SDK、AdManager、会员免广告逻辑一律保留，
        // 如需恢复只需在 activity_main2 重新加入容器并把这里改回 findViewBanner。
    }

    /* JADX INFO: renamed from: com.sidutech.express.MainActivity$3, reason: invalid class name */
    class AnonymousClass3 implements AdManager.AdLoadListener {
        AnonymousClass3() {
        }

        @Override // com.sidutech.express.manager.AdManager.AdLoadListener
        public void onAdLoaded(View adView) {
            if (!MainActivity.VIEW_CALENDAR.equals(MainActivity.this.currentView)) {
                MainActivity.this.adBannerContainer.removeAllViews();
                OutPutUtil.writeLogToFile(MainActivity.this.getApplicationContext(), "广告加载成功但不在日历页面，不显示");
                return;
            }
            if (UserInfoUtil.isValidUltra(MainActivity.this)) {
                MainActivity.this.adBannerContainer.removeAllViews();
                MainActivity.this.adBannerContainer.setVisibility(8);
                OutPutUtil.writeLogToFile(MainActivity.this.getApplicationContext(), "Ultra会员，不显示广告");
                return;
            }
            MainActivity.this.adBannerContainer.removeAllViews();
            if (adView.getLayoutParams() == null) {
                FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
                layoutParams.gravity = 17;
                adView.setLayoutParams(layoutParams);
            }
            MainActivity.this.adBannerContainer.addView(adView);
            MainActivity.this.adBannerContainer.setVisibility(0);
            OutPutUtil.writeLogToFile(MainActivity.this.getApplicationContext(), "广告加载并显示成功");
        }

        @Override // com.sidutech.express.manager.AdManager.AdLoadListener
        public void onAdLoadFailed(int code, String message) {
            if (!MainActivity.VIEW_CALENDAR.equals(MainActivity.this.currentView)) {
                MainActivity.this.adBannerContainer.removeAllViews();
                MainActivity.this.adBannerContainer.setVisibility(8);
            } else {
                if (UserInfoUtil.isValidUltra(MainActivity.this)) {
                    MainActivity.this.adBannerContainer.removeAllViews();
                    MainActivity.this.adBannerContainer.setVisibility(8);
                    return;
                }
                MainActivity.this.adBannerContainer.removeAllViews();
                MainActivity.this.adBannerContainer.setVisibility(8);
                Log.e("AdError", "banner广告加载失败: " + code + " - " + message);
                OutPutUtil.writeLogToFile(MainActivity.this.getApplicationContext(), "广告加载失败: " + code + " - " + message);
                new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.MainActivity$3$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        AnonymousClass3.this.m215lambda$onAdLoadFailed$0$comsidutechexpressMainActivity$3();
                    }
                }, 3000);
            }
        }

        /* JADX INFO: renamed from: lambda$onAdLoadFailed$0$com-sidutech-express-MainActivity$3, reason: not valid java name */
        /* synthetic */ void m215lambda$onAdLoadFailed$0$comsidutechexpressMainActivity$3() {
            if (MainActivity.this.adManager != null && MainActivity.this.adManager.isInitialized() && MainActivity.VIEW_CALENDAR.equals(MainActivity.this.currentView)) {
                MainActivity.this.adManager.loadBannerAd();
            }
        }

        @Override // com.sidutech.express.manager.AdManager.AdLoadListener
        public void onAdClosed() {
            if (MainActivity.this.adBannerContainer != null) {
                MainActivity.this.adBannerContainer.setVisibility(8);
            }
        }
    }

    private void switchToView(String viewType) {
        captureScroll(this.currentView);
        if (viewType != null && viewType.equals(this.currentView) && this.contentContainer.getChildCount() > 0) {
            refreshViewData(viewType);
        }
        this.currentView = viewType;
        clearContentContainer();
        this.bottomActionBar.setVisibility(8);
        this.btnImport.setVisibility(8);
        viewType.hashCode();
        switch (viewType) {
            case "self_mark_calendar":
                showSelfMarkCalendarView();
                break;
            case "received":
                showReceivedExpressView();
                break;
            case "address_group":
                showAddressGroupView();
                break;
            case "calendar":
                showCalendarView();
                break;
            case "identity":
                showIdentityCodeView();
                break;
            default:
                showAddressGroupView();
                break;
        }
    }

    private void setSelectedButton(TextView selectedButton) {
        // M2：选中态统一由 applySegmentState 处理，此方法保留以兼容既有调用点
        if (selectedButton == this.btnPending) {
            applySegmentState(VIEW_ADDRESS_GROUP);
        } else if (selectedButton == this.btnReceived) {
            applySegmentState(VIEW_RECEIVED);
        }
    }

    private void updateCalendarButtonState(boolean selected) {
        if (selected) {
            applySegmentState(VIEW_CALENDAR);
        }
    }

    private void updatePendingButtonState(boolean selected) {
        if (selected) {
            applySegmentState(VIEW_ADDRESS_GROUP);
        }
    }

    private void updateReceivedButtonState(boolean selected) {
        if (selected) {
            applySegmentState(VIEW_RECEIVED);
        }
    }

    private void setSelectedButtonForCalendar() {
        applySegmentState(VIEW_CALENDAR);
    }

    private void restoreButtonState() {
        // M2：原先按 SP(selected_tab) 还原图标选中态，现在由 setupBottomNav 统一还原分段与底栏
        applySegmentState(this.currentSegment);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAddressGroupView() {
        try {
            clearContentContainer();
            this.contentContainer.setVisibility(0);
            this.contentContainer.setBackgroundColor(ContextCompat.getColor(this, R.color.ios_background));
            RecyclerView recyclerView = new RecyclerView(this);
            this.rvAddressGroup = recyclerView;
            recyclerView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
            this.rvAddressGroup.setLayoutManager(new LinearLayoutManager(this));
            this.rvAddressGroup.setItemAnimator(null);
            this.contentContainer.addView(this.rvAddressGroup);
            AddressGroupAdapter addressGroupAdapter = new AddressGroupAdapter(this, new ArrayList(), new AddressGroupAdapter.GroupSelectionListener() { // from class: com.sidutech.express.MainActivity.4
                @Override // com.sidutech.express.adapter.AddressGroupAdapter.GroupSelectionListener
                public void onSelectionChanged(int selectedCount, int totalCount) {
                    MainActivity.this.m160lambda$loadAddressGroupData$20$comsidutechexpressMainActivity(selectedCount, totalCount);
                }
            });
            this.addressGroupAdapter = addressGroupAdapter;
            this.rvAddressGroup.setAdapter(addressGroupAdapter);
            this.bottomActionBar.setVisibility(0);
            SharedPreferencesUtil.saveLastView(this, VIEW_ADDRESS_GROUP);
            this.btnImport.setVisibility(8);
            this.btnFaq.setVisibility(8);
            loadAddressGroupData();
            setSelectedButton(this.btnPending);
            setupShareButton();
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(getApplicationContext(), "闪退原因" + e);
        }
    }

    private void setupShareButton() {
        ((ImageButton) this.bottomActionBar.findViewById(R.id.btn_share)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m189lambda$setupShareButton$14$comsidutechexpressMainActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupShareButton$14$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m189lambda$setupShareButton$14$comsidutechexpressMainActivity(View view) {
        if (checkLogin()) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        Iterator<AddressGroup> it = this.addressGroups.iterator();
        while (it.hasNext()) {
            for (ExpressItem expressItem : it.next().getItems()) {
                if (expressItem.isSelected()) {
                    arrayList.add(expressItem);
                }
            }
        }
        this.shareHelper.shareSelectedItems(arrayList, new AnonymousClass5());
    }

    /* JADX INFO: renamed from: com.sidutech.express.MainActivity$5, reason: invalid class name */
    class AnonymousClass5 implements ShareHelper.ShareListener {
        static /* synthetic */ void lambda$onSuccess$0() {
        }

        AnonymousClass5() {
        }

        @Override // com.sidutech.express.util.ShareHelper.ShareListener
        public void onSuccess() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$5$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.AnonymousClass5.lambda$onSuccess$0();
                }
            });
        }

        @Override // com.sidutech.express.util.ShareHelper.ShareListener
        public void onError(final String message) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$5$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass5.this.m216lambda$onError$1$comsidutechexpressMainActivity$5(message);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onError$1$com-sidutech-express-MainActivity$5, reason: not valid java name */
        /* synthetic */ void m216lambda$onError$1$comsidutechexpressMainActivity$5(String str) {
            Toast.makeText(MainActivity.this, str, 0).show();
        }
    }

    private void updateSelectAllState() {
        int size = 0;
        int i = 0;
        for (AddressGroup addressGroup : this.addressGroups) {
            size += addressGroup.getItems().size();
            Iterator<ExpressItem> it = addressGroup.getItems().iterator();
            while (it.hasNext()) {
                if (it.next().isSelected()) {
                    i++;
                }
            }
        }
        this.cbSelectAll.setOnCheckedChangeListener(null);
        this.cbSelectAll.setChecked(size > 0 && i == size);
        this.cbSelectAll.setEnabled(size > 0);
        this.cbSelectAll.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda13
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m210lambda$updateSelectAllState$15$comsidutechexpressMainActivity(compoundButton, z);
            }
        });
        this.btnConfirmSign.setText(getString(R.string.confirm_sign_count, new Object[]{Integer.valueOf(i)}));
    }

    /* JADX INFO: renamed from: lambda$updateSelectAllState$15$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m210lambda$updateSelectAllState$15$comsidutechexpressMainActivity(CompoundButton compoundButton, boolean z) {
        selectAllItems(z);
    }

    private void selectAllItems(boolean select) {
        for (AddressGroup addressGroup : this.addressGroups) {
            addressGroup.setSelected(select);
            Iterator<ExpressItem> it = addressGroup.getItems().iterator();
            while (it.hasNext()) {
                it.next().setSelected(select);
            }
        }
        AddressGroupAdapter addressGroupAdapter = this.addressGroupAdapter;
        if (addressGroupAdapter != null) {
            addressGroupAdapter.notifyDataSetChanged();
            restoreScroll(VIEW_ADDRESS_GROUP);
        }
        updateSelectAllState();
        m160lambda$loadAddressGroupData$20$comsidutechexpressMainActivity(select ? getTotalItemsCount() : 0, getTotalItemsCount());
    }

    private void confirmSignSelected() {
        if (!SessionManager.isLogIn(this.preferences)) {
            showLoginDialog();
            return;
        }
        ArrayList arrayList = new ArrayList();
        Iterator<AddressGroup> it = this.addressGroups.iterator();
        while (it.hasNext()) {
            for (ExpressItem expressItem : it.next().getItems()) {
                if (expressItem.isSelected()) {
                    arrayList.add(Long.valueOf(expressItem.getId()));
                }
            }
        }
        if (arrayList.isEmpty()) {
            Toast.makeText(this, R.string.select_items_to_sign, 0).show();
            return;
        }
        if (!(UserInfoUtil.isValidVip(this) || UserInfoUtil.isValidUltra(this)) && !UserInfoUtil.isEndDateValid(this)) {
            MonthlyQuotaDao monthlyQuotaDao = MonthlyQuotaDao.getInstance(this);
            int remainingQuota = monthlyQuotaDao.getRemainingQuota();
            if (!monthlyQuotaDao.canSignMore(arrayList.size())) {
                showQuotaInsufficientDialog(remainingQuota);
                return;
            } else if (remainingQuota <= 5) {
                showQuotaWarningDialog(remainingQuota);
            }
        }
        SignHelper.signExpress(this, arrayList, new AnonymousClass6());
    }

    /* JADX INFO: renamed from: com.sidutech.express.MainActivity$6, reason: invalid class name */
    class AnonymousClass6 implements SignHelper.SignCallback {
        AnonymousClass6() {
        }

        @Override // com.sidutech.express.util.SignHelper.SignCallback
        public void onSuccess(int signedCount) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$6$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass6.this.m220lambda$onSuccess$0$comsidutechexpressMainActivity$6();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onSuccess$0$com-sidutech-express-MainActivity$6, reason: not valid java name */
        /* synthetic */ void m220lambda$onSuccess$0$comsidutechexpressMainActivity$6() {
            if (MainActivity.VIEW_ADDRESS_GROUP.equals(MainActivity.this.currentView) && MainActivity.this.addressGroupAdapter != null) {
                MainActivity.this.loadAddressGroupData();
            } else if (SharedPreferencesUtil.getLastView(MainActivity.this).equals(MainActivity.VIEW_ADDRESS_GROUP)) {
                MainActivity.this.showAddressGroupView();
            }
            LocalBroadcastManager.getInstance(MainActivity.this).sendBroadcast(new Intent("ACTION_QUOTA_UPDATED"));
        }

        /* JADX INFO: renamed from: lambda$onNotLoggedIn$1$com-sidutech-express-MainActivity$6, reason: not valid java name */
        /* synthetic */ void m218lambda$onNotLoggedIn$1$comsidutechexpressMainActivity$6() {
            MainActivity.this.showLoginDialog();
        }

        @Override // com.sidutech.express.util.SignHelper.SignCallback
        public void onNotLoggedIn() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$6$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass6.this.m218lambda$onNotLoggedIn$1$comsidutechexpressMainActivity$6();
                }
            });
        }

        @Override // com.sidutech.express.util.SignHelper.SignCallback
        public void onQuotaInsufficient() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$6$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass6.this.m219lambda$onQuotaInsufficient$2$comsidutechexpressMainActivity$6();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onQuotaInsufficient$2$com-sidutech-express-MainActivity$6, reason: not valid java name */
        /* synthetic */ void m219lambda$onQuotaInsufficient$2$comsidutechexpressMainActivity$6() {
            MainActivity.this.showQuotaInsufficientDialog(MonthlyQuotaDao.getInstance(MainActivity.this).getRemainingQuota());
        }

        /* JADX INFO: renamed from: lambda$onError$3$com-sidutech-express-MainActivity$6, reason: not valid java name */
        /* synthetic */ void m217lambda$onError$3$comsidutechexpressMainActivity$6(String str) {
            Toast.makeText(MainActivity.this, "签收失败: " + str, 0).show();
        }

        @Override // com.sidutech.express.util.SignHelper.SignCallback
        public void onError(final String message) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$6$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass6.this.m217lambda$onError$3$comsidutechexpressMainActivity$6(message);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQuotaInsufficientDialog(int remaining) {
        new AlertDialog.Builder(this).setTitle("额度不足").setMessage("本月免费额度剩余" + remaining + "条，不足以完成本次签收。\n\n可通过以下方式获取额外额度：\n1. 通过观看激励视频免费获取额度\n2. 开通会员享受无限额度").setPositiveButton("去免费获取额度", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m201lambda$showQuotaInsufficientDialog$16$comsidutechexpressMainActivity(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).setCancelable(false).show();
    }

    /* JADX INFO: renamed from: lambda$showQuotaInsufficientDialog$16$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m201lambda$showQuotaInsufficientDialog$16$comsidutechexpressMainActivity(DialogInterface dialogInterface, int i) {
        startActivity(new Intent(this, (Class<?>) QuotaManageActivity.class));
    }

    private void submitSignedCountToServer(final int signedCount) {
        String string = getSharedPreferences("config", 0).getString("openid", "");
        if (TextUtils.isEmpty(string)) {
            OutPutUtil.writeLogToFile(this, "提交签收数量失败：用户ID为空");
            return;
        }
        SignCountReq signCountReq = new SignCountReq();
        signCountReq.setUserId(string);
        signCountReq.setBizId(Constant.BIZ_SIGN_COUNT);
        signCountReq.setSignedCount(Long.valueOf(signedCount));
        HttpUtils.asyncPost(URL.SIGN_COUNT, JsonUtil.toJson(signCountReq), new Callback() { // from class: com.sidutech.express.MainActivity.7
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                OutPutUtil.writeLogToFile(MainActivity.this, "提交签收数量失败 - 网络错误: " + e.getMessage());
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    SignCountRes signCountRes = (SignCountRes) JsonUtil.fromJson(response.body().string(), SignCountRes.class);
                    if (signCountRes != null && signCountRes.isSuccess()) {
                        OutPutUtil.writeLogToFile(MainActivity.this, "提交签收数量成功: " + signedCount);
                    } else {
                        OutPutUtil.writeLogToFile(MainActivity.this, "提交签收数量失败: " + (signCountRes != null ? signCountRes.getMsg() : "未知错误"));
                    }
                } catch (Exception e) {
                    OutPutUtil.writeLogToFile(MainActivity.this, "提交签收数量 - 解析响应失败: " + e.getMessage());
                }
            }
        });
    }

    private void clearContentContainer() {
        if (this.contentContainer.getChildCount() > 0) {
            this.contentContainer.removeAllViews();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadAddressGroupData() {
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m162lambda$loadAddressGroupData$22$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadAddressGroupData$22$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m162lambda$loadAddressGroupData$22$comsidutechexpressMainActivity() {
        final List<ExpressItem> allUnreceived = this.expressItemDao.getAllUnreceived();
        HashMap map = new HashMap();
        for (ExpressItem expressItem : allUnreceived) {
            ((List) map.computeIfAbsent(expressItem.getAddress(), new Function() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda58
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return MainActivity.lambda$loadAddressGroupData$17((String) obj);
                }
            })).add(expressItem);
        }
        this.addressGroups.clear();
        for (Object o : map.entrySet()) {
            Map.Entry entry = (Map.Entry) o;
            this.addressGroups.add(new AddressGroup((String) entry.getKey(), (List) entry.getValue()));
        }
        boolean z = UserInfoUtil.isValidVip(this) || UserInfoUtil.isValidUltra(this);
        if (z) {
            List<String> addressOrder = OrderUtil.getAddressOrder(this);
            if (addressOrder != null && !addressOrder.isEmpty()) {
                ArrayList arrayList = new ArrayList();
                for (String str : addressOrder) {
                    for (AddressGroup addressGroup : this.addressGroups) {
                        if (addressGroup.getAddress().equals(str)) {
                            arrayList.add(addressGroup);
                            break;
                        }
                    }
                }
                for (AddressGroup addressGroup2 : this.addressGroups) {
                    if (!addressOrder.contains(addressGroup2.getAddress())) {
                        arrayList.add(addressGroup2);
                    }
                }
                this.addressGroups = arrayList;
            } else {
                Collections.sort(this.addressGroups, new Comparator() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda59
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        return ((AddressGroup) obj).getAddress().compareToIgnoreCase(((AddressGroup) obj2).getAddress());
                    }
                });
            }
        } else {
            Collections.sort(this.addressGroups, new Comparator() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda60
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return ((AddressGroup) obj).getAddress().compareToIgnoreCase(((AddressGroup) obj2).getAddress());
                }
            });
        }
        int i = this.preferences.getInt("pickup_code_sort_mode", 0);
        if (z && i != 0) {
            for (AddressGroup addressGroup3 : this.addressGroups) {
                addressGroup3.setSortMode(i);
                AddressGroupAdapter.sortGroupItems(addressGroup3);
            }
        }
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda61
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m161lambda$loadAddressGroupData$21$comsidutechexpressMainActivity(allUnreceived);
            }
        });
    }

    static /* synthetic */ List lambda$loadAddressGroupData$17(String str) {
        return new ArrayList();
    }

    /* JADX INFO: renamed from: lambda$loadAddressGroupData$21$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m161lambda$loadAddressGroupData$21$comsidutechexpressMainActivity(List list) {
        AddressGroupAdapter addressGroupAdapter = this.addressGroupAdapter;
        if (addressGroupAdapter != null) {
            addressGroupAdapter.setGroups(this.addressGroups);
            this.addressGroupAdapter.notifyDataSetChanged();
            restoreScroll(VIEW_ADDRESS_GROUP);
        } else {
            AddressGroupAdapter addressGroupAdapter2 = new AddressGroupAdapter(this, this.addressGroups, new AddressGroupAdapter.GroupSelectionListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda50
                @Override // com.sidutech.express.adapter.AddressGroupAdapter.GroupSelectionListener
                public final void onSelectionChanged(int i, int i2) {
                    MainActivity.this.m160lambda$loadAddressGroupData$20$comsidutechexpressMainActivity(i, i2);
                }
            });
            this.addressGroupAdapter = addressGroupAdapter2;
            this.rvAddressGroup.setAdapter(addressGroupAdapter2);
        }
        m160lambda$loadAddressGroupData$20$comsidutechexpressMainActivity(calculateSelectedCount(), getTotalItemsCount());
        updateSummaryCard(getTotalItemsCount());
        int count = this.expressItemDao.getCount();
        this.btnImport.setVisibility(count == 0 ? 0 : 8);
        this.btnFaq.setVisibility(count == 0 ? 0 : 8);
        // 全新安装（库里一条都没有）时也要有标题，否则空屏只剩一个按钮
        this.txtEmpty.setVisibility(count == 0 ? 0 : 8);
        if (list == null || list.size() != 0 || count <= 0) {
            return;
        }
        this.txtEmpty.setVisibility(0);
    }

    private int calculateSelectedCount() {
        Iterator<AddressGroup> it = this.addressGroups.iterator();
        int i = 0;
        while (it.hasNext()) {
            Iterator<ExpressItem> it2 = it.next().getItems().iterator();
            while (it2.hasNext()) {
                if (it2.next().isSelected()) {
                    i++;
                }
            }
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: updateBottomActionBar, reason: merged with bridge method [inline-methods] */
    public void m160lambda$loadAddressGroupData$20$comsidutechexpressMainActivity(int selectedCount, int totalCount) {
        CheckBox checkBox = this.cbSelectAll;
        if (checkBox != null) {
            checkBox.setOnCheckedChangeListener(null);
            this.cbSelectAll.setChecked(selectedCount == totalCount && totalCount > 0);
            this.cbSelectAll.setEnabled(totalCount > 0);
            this.cbSelectAll.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda35
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    MainActivity.this.m209lambda$updateBottomActionBar$23$comsidutechexpressMainActivity(compoundButton, z);
                }
            });
        }
        Button button = this.btnConfirmSign;
        if (button != null) {
            button.setText(getString(R.string.confirm_sign_count, new Object[]{Integer.valueOf(selectedCount)}));
            if (selectedCount > 0) {
                this.btnConfirmSign.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_brand)));
                this.btnConfirmSign.setTextColor(ContextCompat.getColor(this, R.color.color_on_brand));
                this.btnConfirmSign.setEnabled(true);
                this.btnConfirmSign.animate().scaleX(1.08f).scaleY(1.08f).translationY(-6.0f).setDuration(150L).setListener(new AnimatorListenerAdapter() { // from class: com.sidutech.express.MainActivity.8
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        MainActivity.this.btnConfirmSign.animate().scaleX(1.0f).scaleY(1.0f).translationY(0.0f).setDuration(120L).start();
                    }
                }).start();
            } else {
                this.btnConfirmSign.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_surface_alt)));
                this.btnConfirmSign.setTextColor(ContextCompat.getColor(this, R.color.color_text_disabled));
                this.btnConfirmSign.setEnabled(false);
            }
        }
        ImageButton imageButton = (ImageButton) this.bottomActionBar.findViewById(R.id.btn_share);
        if (imageButton != null) {
            if (selectedCount > 0) {
                imageButton.setAlpha(1.0f);
                imageButton.setEnabled(true);
                imageButton.setImageAlpha(255);
            } else {
                imageButton.setAlpha(0.5f);
                imageButton.setEnabled(false);
                imageButton.setImageAlpha(128);
            }
        }
    }

    /* JADX INFO: renamed from: lambda$updateBottomActionBar$23$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m209lambda$updateBottomActionBar$23$comsidutechexpressMainActivity(CompoundButton compoundButton, boolean z) {
        AddressGroupAdapter addressGroupAdapter = this.addressGroupAdapter;
        if (addressGroupAdapter != null) {
            addressGroupAdapter.selectAllGroups(z);
        }
    }

    private void initConfirmButton() {
        Button button = (Button) this.bottomActionBar.findViewById(R.id.btn_confirm_sign);
        this.btnConfirmSign = button;
        button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.disabled_gray)));
        this.btnConfirmSign.setEnabled(false);
    }

    private int getTotalItemsCount() {
        Iterator<AddressGroup> it = this.addressGroups.iterator();
        int size = 0;
        while (it.hasNext()) {
            size += it.next().getItems().size();
        }
        return size;
    }

    private void setUpClick() {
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

    /* JADX INFO: renamed from: lambda$setUpClick$24$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m181lambda$setUpClick$24$comsidutechexpressMainActivity(View view) {
        showReceivedExpressView();
    }

    /* JADX INFO: renamed from: lambda$setUpClick$25$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m182lambda$setUpClick$25$comsidutechexpressMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) MeActivity.class));
    }

    /* JADX INFO: renamed from: lambda$setUpClick$27$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m184lambda$setUpClick$27$comsidutechexpressMainActivity(final View view) {
        view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100L).withEndAction(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda49
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m183lambda$setUpClick$26$comsidutechexpressMainActivity(view);
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$setUpClick$26$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m183lambda$setUpClick$26$comsidutechexpressMainActivity(View view) {
        view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100L).start();
        if (this.isWaitingForPermissionResult) {
            if (SmsPermissionHelper.hasAllSmsPermissions(this)) {
                importExpressFromSMS(true);
                this.isWaitingForPermissionResult = false;
                this.btnImport.setText("导入快递信息");
                return;
            }
            Toast.makeText(this, "请先完成所有权限设置，请阅读以下常见问题完成设置", 0).show();
            return;
        }
        checkAndRequestAllSmsPermissionsWithNotification();
    }

    /* JADX INFO: renamed from: lambda$setUpClick$28$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m185lambda$setUpClick$28$comsidutechexpressMainActivity(View view) {
        openWebView(Constant.FAQ_URL, "常见问题");
    }

    private void openWebView(String url, String title) {
        try {
            Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
            intent.putExtra("url", url);
            intent.putExtra("title", title);
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Log.e("MainActivity", "WebViewActivity not found: " + e.getMessage());
            Toast.makeText(this, "网页功能暂不可用", 0).show();
        }
    }

    private void checkAndRequestAllSmsPermissionsWithNotification() {
        if (SmsPermissionHelper.hasAllSmsPermissions(this)) {
            SmsPermissionHelper.checkNotificationSmsPermission(this, new SmsPermissionHelper.PermissionCallback() { // from class: com.sidutech.express.MainActivity.9
                @Override // com.sidutech.express.util.SmsPermissionHelper.PermissionCallback
                public void onAllPermissionsGranted() {
                    MainActivity.this.importExpressFromSMS(true);
                    MainActivity.this.isWaitingForPermissionResult = false;
                }

                @Override // com.sidutech.express.util.SmsPermissionHelper.PermissionCallback
                public void onPermissionDenied() {
                    MainActivity.this.isWaitingForPermissionResult = true;
                    MainActivity.this.btnImport.setText("点击导入快递信息");
                    Toast.makeText(MainActivity.this, "请确保所有权限都已设置", 0).show();
                }
            });
        } else {
            SmsPermissionHelper.requestAllSmsPermissions(this, 200);
        }
    }

    private void showQuotaWarningDialog(int remaining) {
        SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        long j = sharedPreferences.getLong("last_quota_warning_time", 0L);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(j);
        int i = calendar.get(1);
        int i2 = calendar.get(2);
        Calendar calendar2 = Calendar.getInstance();
        int i3 = calendar2.get(1);
        int i4 = calendar2.get(2);
        if (i == i3 && i2 == i4) {
            return;
        }
        sharedPreferences.edit().putLong("last_quota_warning_time", System.currentTimeMillis()).apply();
        new AlertDialog.Builder(this).setTitle("本月额度提醒").setMessage("本月免费额度剩余" + remaining + "条，请您关注。\n\n建议提前获取通过免费加额度入口领取或开通会员。").setPositiveButton("确定", (DialogInterface.OnClickListener) null).setCancelable(true).show();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200) {
            if (SmsPermissionHelper.hasAllSmsPermissions(this)) {
                SmsPermissionHelper.checkNotificationSmsPermission(this, new AnonymousClass10());
            } else {
                runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda38
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m178lambda$onRequestPermissionsResult$29$comsidutechexpressMainActivity();
                    }
                });
            }
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.MainActivity$10, reason: invalid class name */
    class AnonymousClass10 implements SmsPermissionHelper.PermissionCallback {
        AnonymousClass10() {
        }

        @Override // com.sidutech.express.util.SmsPermissionHelper.PermissionCallback
        public void onAllPermissionsGranted() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$10$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass10.this.m211lambda$onAllPermissionsGranted$0$comsidutechexpressMainActivity$10();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAllPermissionsGranted$0$com-sidutech-express-MainActivity$10, reason: not valid java name */
        /* synthetic */ void m211lambda$onAllPermissionsGranted$0$comsidutechexpressMainActivity$10() {
            MainActivity.this.isWaitingForPermissionResult = true;
            MainActivity.this.btnImport.setText("点击导入快递信息");
            Toast.makeText(MainActivity.this, "权限设置完成，请点击按钮导入快递信息", 0).show();
        }

        @Override // com.sidutech.express.util.SmsPermissionHelper.PermissionCallback
        public void onPermissionDenied() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$10$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass10.this.m212lambda$onPermissionDenied$1$comsidutechexpressMainActivity$10();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onPermissionDenied$1$com-sidutech-express-MainActivity$10, reason: not valid java name */
        /* synthetic */ void m212lambda$onPermissionDenied$1$comsidutechexpressMainActivity$10() {
            Toast.makeText(MainActivity.this, "请完成所有权限设置以获得完整功能", 0).show();
            MainActivity.this.isWaitingForPermissionResult = true;
            MainActivity.this.btnImport.setText("导入快递信息");
        }
    }

    /* JADX INFO: renamed from: lambda$onRequestPermissionsResult$29$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m178lambda$onRequestPermissionsResult$29$comsidutechexpressMainActivity() {
        Toast.makeText(this, "部分权限被拒绝，请重新设置", 0).show();
        this.isWaitingForPermissionResult = false;
        this.btnImport.setText("导入快递信息");
    }

    private void showReceivedExpressView() {
        clearContentContainer();
        this.contentContainer.setVisibility(0);
        this.contentContainer.setBackgroundColor(ContextCompat.getColor(this, R.color.ios_background));
        this.txtEmpty.setVisibility(8);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        RecyclerView recyclerView = new RecyclerView(this);
        this.rvReceived = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.rvReceived.setItemAnimator(null);
        this.rvReceived.setAdapter(new ReceivedGroupedAdapter(this, new ArrayList(), new ReceivedGroupedAdapter.OnItemActionListener() { // from class: com.sidutech.express.MainActivity.11
            @Override // com.sidutech.express.adapter.ReceivedGroupedAdapter.OnItemActionListener
            public void onMarkUnreceived(ExpressItem item) {
                SignHelper.unsignExpress(MainActivity.this, item.getId());
                // 原实现的刷新回调在反编译产物中缺失，取消签收后由 SignHelper 内部刷新卡片
            }
        }));
        linearLayout.addView(this.rvReceived);
        this.contentContainer.addView(linearLayout);
        this.bottomActionBar.setVisibility(8);
        SharedPreferencesUtil.saveLastView(this, "received");
        this.btnImport.setVisibility(8);
        this.btnFaq.setVisibility(8);
        loadReceivedGroupedData();
        setSelectedButton(this.btnReceived);
    }

    private void showIdentityCodeView() {
        clearContentContainer();
        this.contentContainer.setVisibility(0);
        this.contentContainer.setBackgroundColor(ContextCompat.getColor(this, R.color.color_bg));
        this.txtEmpty.setVisibility(8);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        scrollView.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        int padH = (int) getResources().getDimension(R.dimen.page_margin);
        root.setPadding(padH, (int) getResources().getDimension(R.dimen.space_3), padH,
                (int) getResources().getDimension(R.dimen.space_6));
        scrollView.addView(root);

        // 说明卡
        root.addView(createIdentityIntroCard());

        // 第一组：出示身份码（3）
        root.addView(createSectionTitle("出示身份码", "3 个"));
        LinearLayout group1 = createIdentityGroup();
        Destination[] showCodes = {Destination.PINDUODUO, Destination.TAOBAO, Destination.CAINIAO};
        for (int i = 0; i < showCodes.length; i++) {
            if (i > 0) {
                group1.addView(createIdentityDivider());
            }
            group1.addView(createIdentityRow(showCodes[i], false));
        }
        root.addView(group1);

        // 第二组：查看待取（5）
        root.addView(createSectionTitle("查看待取", "5 个平台"));
        LinearLayout group2 = createIdentityGroup();
        Destination[] pending = {Destination.TAOBAO_PENDING, Destination.PINDUODUO_PENDING, Destination.JD,
                Destination.CAINIAO_PENDING, Destination.XHS};
        for (int i = 0; i < pending.length; i++) {
            if (i > 0) {
                group2.addView(createIdentityDivider());
            }
            group2.addView(createIdentityRow(pending[i], true));
        }
        root.addView(group2);

        TextView footer = new TextView(this);
        footer.setText("码由各平台自己生成，这里只负责一步跳过去");
        footer.setTextColor(ContextCompat.getColor(this, R.color.color_text_tertiary));
        footer.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_caption));
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1, -2);
        footerLp.topMargin = (int) getResources().getDimension(R.dimen.space_4);
        footer.setLayoutParams(footerLp);
        root.addView(footer);

        this.contentContainer.addView(scrollView);
        this.bottomActionBar.setVisibility(8);
        this.btnImport.setVisibility(8);
        this.btnFaq.setVisibility(8);
        SharedPreferencesUtil.saveLastView(this, VIEW_IDENTITY);
    }

    /**
     * 身份码页顶部说明卡：解释"这些入口会直接打开对应 App 的身份码页面"。
     * 纯说明文案，不编造任何码值（真实码由目标 App 生成）。
     */
    private LinearLayout createIdentityIntroCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        card.setLayoutParams(lp);
        card.setBackgroundResource(R.drawable.bg_info_card);
        int pad = (int) getResources().getDimension(R.dimen.card_padding);
        card.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("取件不用再翻 App");
        title.setTextColor(ContextCompat.getColor(this, R.color.brand_700));
        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_body_secondary));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(title);

        TextView desc = new TextView(this);
        desc.setText("点下面任意一项，会直接打开对应 App 的身份码 / 出库码页面，到驿站出示即可。");
        desc.setTextColor(ContextCompat.getColor(this, R.color.color_text_secondary));
        desc.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_caption));
        desc.setLineSpacing(getResources().getDimension(R.dimen.space_1), 1.0f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = (int) getResources().getDimension(R.dimen.space_1);
        desc.setLayoutParams(descLp);
        card.addView(desc);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = (int) getResources().getDimension(R.dimen.space_2);
        card.setLayoutParams(cardLp);
        return card;
    }

    private LinearLayout createSectionTitle(String text) {
        return createSectionTitle(text, null);
    }

    private LinearLayout createSectionTitle(String text, String trailing) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(0);
        wrap.setGravity(16);
        LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(-1, -2);
        wrapLp.topMargin = (int) getResources().getDimension(R.dimen.space_5);
        wrapLp.bottomMargin = (int) getResources().getDimension(R.dimen.space_2);
        wrap.setLayoutParams(wrapLp);

        TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(ContextCompat.getColor(this, R.color.color_text_primary));
        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_body_secondary));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        wrap.addView(title);

        if (trailing != null) {
            TextView tail = new TextView(this);
            tail.setText(trailing);
            tail.setTextColor(ContextCompat.getColor(this, R.color.color_text_tertiary));
            tail.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_caption));
            tail.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
            wrap.addView(tail);
        }
        return wrap;
    }

    /**
     * 身份码列表行（不再是一张独立卡片，而是分组卡里的一行）
     * · 优先显示设备上已安装 App 的真实图标；没装则降级为「浅底 + 品牌色汉字」
     * · 行高 64dp / 图标 40dp / 右箭头 16dp，与「我的」列表同一套规格
     */
    private View createIdentityRow(final Destination d, boolean withSubtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);
        row.setGravity(16);
        row.setBackgroundResource(R.drawable.bg_row_ripple);
        row.setClickable(true);
        row.setFocusable(true);
        int padH = (int) getResources().getDimension(R.dimen.card_padding);
        row.setPadding(padH, 0, padH, 0);
        row.setMinimumHeight(dip2px(64.0f));

        // 图标容器：白底 + 发丝描边，真图标与降级字都放得下
        FrameLayout iconBox = new FrameLayout(this);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(dip2px(40.0f), dip2px(40.0f));
        iconBox.setLayoutParams(boxLp);
        iconBox.setBackgroundResource(R.drawable.bg_icon_soft);

        android.graphics.drawable.Drawable realIcon = loadPlatformIcon(d.packageName);
        if (realIcon != null) {
            ImageView icon = new ImageView(this);
            FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(-1, -1);
            int inset = dip2px(2.0f);
            iconLp.setMargins(inset, inset, inset, inset);
            icon.setLayoutParams(iconLp);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageDrawable(realIcon);
            iconBox.addView(icon);
        } else {
            TextView mark = new TextView(this);
            mark.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
            mark.setGravity(17);
            mark.setText(d.mark);
            mark.setTextColor(identityBrandColor(d));
            mark.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_body_secondary));
            mark.setTypeface(null, android.graphics.Typeface.BOLD);
            mark.setIncludeFontPadding(false);
            iconBox.addView(mark);
        }
        row.addView(iconBox);

        // 文案
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(1);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));

        TextView title = new TextView(this);
        title.setText(d.title);
        title.setTextColor(ContextCompat.getColor(this, R.color.color_text_primary));
        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_body_secondary));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);

        String subtitle = withSubtitle ? identitySubtitleFor(d) : null;
        if (subtitle != null) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(ContextCompat.getColor(this, R.color.color_text_tertiary));
            sub.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_caption));
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
            subLp.topMargin = (int) getResources().getDimension(R.dimen.space_1);
            sub.setLayoutParams(subLp);
            texts.addView(sub);
        }
        row.addView(texts);

        ImageView chevron = new ImageView(this);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(dip2px(16.0f), dip2px(16.0f));
        chLp.setMarginStart((int) getResources().getDimension(R.dimen.space_2));
        chevron.setLayoutParams(chLp);
        chevron.setImageResource(R.drawable.ic_arrow_right);
        chevron.setColorFilter(ContextCompat.getColor(this, R.color.color_text_disabled));
        chevron.setContentDescription(null);
        row.addView(chevron);

        row.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m153lambda$createIdentityCard$30$comsidutechexpressMainActivity(d, view);
            }
        });
        return row;
    }

    /** 分组卡：白底 + 16dp 圆角 + 发丝描边，行之间 1dp 分割线（左侧让出图标宽度） */
    private LinearLayout createIdentityGroup() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(1);
        card.setBackgroundResource(R.drawable.bg_card_surface);
        card.setClipToOutline(true);
        return card;
    }

    private View createIdentityDivider() {
        View v = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, getResources().getDimensionPixelSize(R.dimen.stroke_hairline));
        int indent = (int) getResources().getDimension(R.dimen.card_padding) + dip2px(40.0f) + (int) getResources().getDimension(R.dimen.space_3);
        lp.setMarginStart(indent);
        v.setLayoutParams(lp);
        v.setBackgroundColor(ContextCompat.getColor(this, R.color.color_divider));
        return v;
    }

    /* JADX INFO: renamed from: lambda$createIdentityCard$30$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m153lambda$createIdentityCard$30$comsidutechexpressMainActivity(Destination destination, View view) {
        launchIdentityOrDestination(destination);
    }

    /* JADX INFO: renamed from: com.sidutech.express.MainActivity$17, reason: invalid class name */
    static /* synthetic */ class AnonymousClass17 {
        static final /* synthetic */ int[] $SwitchMap$cn$pickup$launcher$Destination;

        static {
            int[] iArr = new int[Destination.values().length];
            $SwitchMap$cn$pickup$launcher$Destination = iArr;
            try {
                iArr[Destination.PINDUODUO.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.TAOBAO.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.PINDUODUO_PENDING.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.TAOBAO_PENDING.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.CAINIAO.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.CAINIAO_PENDING.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.JD.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$cn$pickup$launcher$Destination[Destination.XHS.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    private void launchIdentityOrDestination(Destination d) {
        int i = AnonymousClass17.$SwitchMap$cn$pickup$launcher$Destination[d.ordinal()];
        if (i == 1) {
            this.identityCodeHelper.openPddIdentity();
        } else if (i == 2) {
            this.identityCodeHelper.openTaobaoIdentity();
        } else {
            d.launch(this);
        }
    }

    /** 平台品牌色（降级汉字与角标用）。真图标能取到时不依赖它 */
    private int identityBrandColor(Destination d) {
        switch (d) {
            case PINDUODUO:
            case PINDUODUO_PENDING:
                return 0xFFE02E24;
            case TAOBAO:
            case TAOBAO_PENDING:
                return 0xFFFF4400;
            case CAINIAO:
            case CAINIAO_PENDING:
                return 0xFF00A0E9;
            case JD:
                return 0xFFE1251B;
            case XHS:
                return 0xFFFF2442;
            default:
                return 0xFF5A5F66;
        }
    }

    /** 取设备上已安装 App 的真实图标；没装或取不到返回 null */
    private android.graphics.drawable.Drawable loadPlatformIcon(String packageName) {
        try {
            return getPackageManager().getApplicationIcon(packageName);
        } catch (Exception e) {
            return null;
        }
    }

    private String identitySubtitleFor(Destination d) {
        int i = AnonymousClass17.$SwitchMap$cn$pickup$launcher$Destination[d.ordinal()];
        if (i == 1 || i == 5) {
            // 出示类：说明"打开哪个 App 的什么码"，避免与下方"查看待取"混淆
            if (d == Destination.PINDUODUO) {
                return "打开拼多多 · 出示身份码";
            }
            if (d == Destination.TAOBAO) {
                return "打开淘宝 · 出示身份码";
            }
            return "打开菜鸟 · 出示出库码";
        }
        if (i == 3 || i == 4) {
            return d == Destination.PINDUODUO_PENDING ? "打开拼多多包裹待取列表" : "打开淘宝待取列表";
        }
        if (i == 6) {
            return "打开菜鸟驿站待取列表";
        }
        if (i == 7) {
            return "打开京东订单列表";
        }
        if (i == 8) {
            return "打开小红书订单列表";
        }
        return null;
    }

    private void loadReceivedGroupedData() {
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m168lambda$loadReceivedGroupedData$32$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadReceivedGroupedData$32$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m168lambda$loadReceivedGroupedData$32$comsidutechexpressMainActivity() {
        final List<DateGroup> receivedGroupedByReceivedDate = this.expressItemDao.getReceivedGroupedByReceivedDate();
        final ReceivedGroupedAdapter.StatisticsData statisticsData = new ReceivedGroupedAdapter.StatisticsData(this.expressItemDao.getTodayReceivedCount(), this.expressItemDao.getWeekReceivedCount(), this.expressItemDao.getMonthReceivedCount(), this.expressItemDao.getYearReceivedCount());
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda36
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m167lambda$loadReceivedGroupedData$31$comsidutechexpressMainActivity(receivedGroupedByReceivedDate, statisticsData);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$loadReceivedGroupedData$31$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m167lambda$loadReceivedGroupedData$31$comsidutechexpressMainActivity(List list, ReceivedGroupedAdapter.StatisticsData statisticsData) {
        if (this.rvReceived.getAdapter() instanceof ReceivedGroupedAdapter) {
            ((ReceivedGroupedAdapter) this.rvReceived.getAdapter()).updateAllData(list, statisticsData);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPendingData() {
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m166lambda$loadPendingData$34$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadPendingData$34$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m166lambda$loadPendingData$34$comsidutechexpressMainActivity() {
        final List<ExpressItem> allUnreceived = this.expressItemDao.getAllUnreceived();
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda52
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m165lambda$loadPendingData$33$comsidutechexpressMainActivity(allUnreceived);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$loadPendingData$33$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m165lambda$loadPendingData$33$comsidutechexpressMainActivity(List list) {
        PendingExpressAdapter pendingExpressAdapter = this.pendingAdapter;
        if (pendingExpressAdapter == null) {
            this.pendingAdapter = new PendingExpressAdapter(list);
        } else {
            pendingExpressAdapter.updateItems(list);
        }
    }

    private boolean checkLogin() {
        if (SessionManager.isLogIn(this.preferences)) {
            return false;
        }
        startActivity(new Intent(this, (Class<?>) MeActivity.class));
        Toast.makeText(this, "请先登录", 0).show();
        return true;
    }

    private void startAlarmService() {
        startService(new Intent(this, (Class<?>) AlarmService.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadDataFromDb() {
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m164lambda$loadDataFromDb$36$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadDataFromDb$36$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m164lambda$loadDataFromDb$36$comsidutechexpressMainActivity() {
        final List<ExpressItem> all = this.expressItemDao.getAll();
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda63
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m163lambda$loadDataFromDb$35$comsidutechexpressMainActivity(all);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$loadDataFromDb$35$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m163lambda$loadDataFromDb$35$comsidutechexpressMainActivity(List list) {
        groupItemsByDate(list);
        this.btnImport.setVisibility(this.dateGroups.isEmpty() ? 0 : 8);
        DateGroupAdapter dateGroupAdapter = this.dateGroupAdapter;
        if (dateGroupAdapter == null) {
            initAdapter();
        } else {
            dateGroupAdapter.notifyDataSetChanged();
            restoreScroll("received");
        }
    }

    public void importExpressFromSMS(final boolean isBtn) {
        UserIdUtil.getOpenId(getApplicationContext());
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                try {
                    MainActivity.this.m157lambda$importExpressFromSMS$40$comsidutechexpressMainActivity(isBtn);
                } catch (Throwable t) {
                    Log.e("MainActivity", "后台任务异常", t);
                }
        }
        }).start();
    }

    /* JADX WARN: Code duplicated, block: B:64:0x0259 A[PHI: r18 r19 r20 r22 r23
  0x0259: PHI (r18v5 java.lang.String) = (r18v3 java.lang.String), (r18v4 java.lang.String), (r18v6 java.lang.String) binds: [B:57:0x0241, B:63:0x0257, B:60:0x024c] A[DONT_GENERATE, DONT_INLINE]
  0x0259: PHI (r19v5 java.lang.String) = (r19v3 java.lang.String), (r19v4 java.lang.String), (r19v6 java.lang.String) binds: [B:57:0x0241, B:63:0x0257, B:60:0x024c] A[DONT_GENERATE, DONT_INLINE]
  0x0259: PHI (r20v5 long) = (r20v3 long), (r20v4 long), (r20v6 long) binds: [B:57:0x0241, B:63:0x0257, B:60:0x024c] A[DONT_GENERATE, DONT_INLINE]
  0x0259: PHI (r22v4 android.database.Cursor) = (r22v2 android.database.Cursor), (r22v3 android.database.Cursor), (r22v5 android.database.Cursor) binds: [B:57:0x0241, B:63:0x0257, B:60:0x024c] A[DONT_GENERATE, DONT_INLINE]
  0x0259: PHI (r23v5 java.lang.String) = (r23v3 java.lang.String), (r23v4 java.lang.String), (r23v6 java.lang.String) binds: [B:57:0x0241, B:63:0x0257, B:60:0x024c] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:91:0x025c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:92:0x025c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:93:0x025c A[SYNTHETIC] */
    /* JADX INFO: renamed from: lambda$importExpressFromSMS$40$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m157lambda$importExpressFromSMS$40$comsidutechexpressMainActivity(final boolean z) throws Throwable {
        String str = null;
        String str2 = null;
        long j = 0L;
        String str3 = "body";
        String str4 = ExpressDbHelper.COLUMN_ADDRESS;
        String str5 = "body";
        long jCurrentTimeMillis = System.currentTimeMillis() - 2592000000L;
        int i = 25;
        char c = 0;
        int i2 = 1;
        Uri[] uriArr = {Uri.parse("content://sms/inbox"), Uri.parse("content://mms-sms/conversations/"), Uri.parse("content://sms/"), Uri.parse("content://sms/all"), Uri.parse("content://sms/raw"), Uri.parse("content://com.huawei.hsm.smsprovider/sms"), Uri.parse("content://com.huawei.hsm.smsprovider/sms/inbox"), Uri.parse("content://com.android.huawei.sms/sms"), Uri.parse("content://com.huawei.message/sms"), Uri.parse("content://com.hihonor.mms/sms"), Uri.parse("content://com.hihonor.mms.provider/sms"), Uri.parse("content://com.vivo.sms.provider/sms"), Uri.parse("content://com.vivo.sms.provider/sms/inbox"), Uri.parse("content://com.android.mms.provider/sms"), Uri.parse("content://com.bbk.sms.provider/sms"), Uri.parse("content://com.bbk.sms.provider/sms/inbox"), Uri.parse("content://com.vivo.space.provider/sms"), Uri.parse("content://com.iqoo.sms.provider/sms"), Uri.parse("content://com.iqoo.sms.provider/sms/inbox"), Uri.parse("content://sms/notifications"), Uri.parse("content://sms/notification"), Uri.parse("content://mms-sms/notifications"), Uri.parse("content://com.android.mms/notifications"), Uri.parse("content://com.google.android.apps.messaging/notifications"), Uri.parse("content://com.android.providers.telephony/notifications")};
        StringBuffer stringBuffer = new StringBuffer();
        final ArrayList arrayList = new ArrayList();
        HashSet hashSet = new HashSet();
        int i3 = 0;
        while (i3 < i) {
            Uri uri = uriArr[i3];
            Cursor cursor = null;
            try {
                ContentResolver contentResolver = getContentResolver();
                String[] strArr = {"_id", str5, ExpressDbHelper.COLUMN_DATE, str4, str3};
                String[] strArr2 = new String[i2];
                strArr2[c] = String.valueOf(jCurrentTimeMillis);
                Cursor cursorQuery = contentResolver.query(uri, strArr, "date > ?", strArr2, "date DESC");
                if (cursorQuery != null) {
                    while (cursorQuery.moveToNext()) {
                        try {
                            try {
                                String string = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(str5));
                                String string2 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(str4));
                                str2 = str4;
                                try {
                                    int i4 = cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow(str3));
                                    str = str3;
                                    try {
                                        j = jCurrentTimeMillis;
                                        try {
                                            try {
                                                if (hashSet.add((string != null ? string.trim() : "") + "|" + (string2 != null ? string2 : "") + "|" + cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE)))) {
                                                    stringBuffer.append("\n\n短信来源: ").append(string2).append("\n类型: ").append(i4).append("\n内容: ").append(string);
                                                    ExpressItem smsMessage = parseSmsMessage(string);
                                                    if (smsMessage != null) {
                                                        smsMessage.setDate(new Date(cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE))));
                                                        smsMessage.setRawSms(string);
                                                        arrayList.add(smsMessage);
                                                    } else {
                                                        continue;
                                                    }
                                                }
                                                str4 = str2;
                                                str3 = str;
                                                jCurrentTimeMillis = j;
                                                str5 = str5;
                                            } catch (IllegalArgumentException unused) {
                                                cursor = cursorQuery;
                                                if (cursor != null) {
                                                    cursor.close();
                                                }
                                                i3++;
                                                str4 = str2;
                                                str3 = str;
                                                jCurrentTimeMillis = j;
                                                str5 = str5;
                                                i = 25;
                                                c = 0;
                                                i2 = 1;
                                            } catch (SecurityException unused2) {
                                                cursor = cursorQuery;
                                                if (cursor != null) {
                                                    cursor.close();
                                                }
                                                i3++;
                                                str4 = str2;
                                                str3 = str;
                                                jCurrentTimeMillis = j;
                                                str5 = str5;
                                                i = 25;
                                                c = 0;
                                                i2 = 1;
                                            } catch (Exception unused3) {
                                                cursor = cursorQuery;
                                                if (cursor != null) {
                                                    cursor.close();
                                                }
                                                i3++;
                                                str4 = str2;
                                                str3 = str;
                                                jCurrentTimeMillis = j;
                                                str5 = str5;
                                                i = 25;
                                                c = 0;
                                                i2 = 1;
                                            }
                                        } catch (IllegalArgumentException unused4) {
                                            str5 = str5;
                                        } catch (SecurityException unused5) {
                                            str5 = str5;
                                        } catch (Exception unused6) {
                                            str5 = str5;
                                        }
                                    } catch (IllegalArgumentException unused7) {
                                        str5 = str5;
                                        j = jCurrentTimeMillis;
                                        cursor = cursorQuery;
                                        if (cursor != null) {
                                            cursor.close();
                                        }
                                        i3++;
                                        str4 = str2;
                                        str3 = str;
                                        jCurrentTimeMillis = j;
                                        str5 = str5;
                                        i = 25;
                                        c = 0;
                                        i2 = 1;
                                    } catch (SecurityException unused8) {
                                        str5 = str5;
                                        j = jCurrentTimeMillis;
                                        cursor = cursorQuery;
                                        if (cursor != null) {
                                            cursor.close();
                                        }
                                        i3++;
                                        str4 = str2;
                                        str3 = str;
                                        jCurrentTimeMillis = j;
                                        str5 = str5;
                                        i = 25;
                                        c = 0;
                                        i2 = 1;
                                    } catch (Exception unused9) {
                                        str5 = str5;
                                        j = jCurrentTimeMillis;
                                        cursor = cursorQuery;
                                        if (cursor != null) {
                                            cursor.close();
                                        }
                                        i3++;
                                        str4 = str2;
                                        str3 = str;
                                        jCurrentTimeMillis = j;
                                        str5 = str5;
                                        i = 25;
                                        c = 0;
                                        i2 = 1;
                                    }
                                } catch (IllegalArgumentException unused10) {
                                    str = str3;
                                } catch (SecurityException unused11) {
                                    str = str3;
                                } catch (Exception unused12) {
                                    str = str3;
                                }
                            } catch (Throwable th) {
                                th = th;
                                cursor = cursorQuery;
                                if (cursor != null) {
                                    cursor.close();
                                }
                                throw th;
                            }
                        } catch (IllegalArgumentException unused13) {
                            str = str3;
                            str2 = str4;
                        } catch (SecurityException unused14) {
                            str = str3;
                            str2 = str4;
                        } catch (Exception unused15) {
                            str = str3;
                            str2 = str4;
                        }
                    }
                }
                str = str3;
                str2 = str4;
                str5 = str5;
                j = jCurrentTimeMillis;
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
            } catch (IllegalArgumentException unused16) {
                str = str3;
                str2 = str4;
                str5 = str5;
                j = jCurrentTimeMillis;
            } catch (SecurityException unused17) {
                str = str3;
                str2 = str4;
                str5 = str5;
                j = jCurrentTimeMillis;
            } catch (Exception unused18) {
                str = str3;
                str2 = str4;
                str5 = str5;
                j = jCurrentTimeMillis;
            } catch (Throwable th2) {
            }
            i3++;
            str4 = str2;
            str3 = str;
            jCurrentTimeMillis = j;
            str5 = str5;
            i = 25;
            c = 0;
            i2 = 1;
        }
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m156lambda$importExpressFromSMS$39$comsidutechexpressMainActivity(arrayList, z);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$importExpressFromSMS$39$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m156lambda$importExpressFromSMS$39$comsidutechexpressMainActivity(final List list, boolean z) {
        if (!list.isEmpty()) {
            new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda65
                @Override // java.lang.Runnable
                public final void run() {
                    try {
                        MainActivity.this.m155lambda$importExpressFromSMS$38$comsidutechexpressMainActivity(list);
                    } catch (Throwable t) {
                        Log.e("MainActivity", "后台任务异常", t);
                    }
            }
            }).start();
        } else if (z) {
            Toast.makeText(this, "7天内暂无快递短信", 0).show();
        }
    }

    /* JADX INFO: renamed from: lambda$importExpressFromSMS$38$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m155lambda$importExpressFromSMS$38$comsidutechexpressMainActivity(List list) throws Throwable {
        this.expressItemDao.bulkInsert(list);
        ExpressWidgetProvider.updateAllWidgets(this);
        OutPutUtil.writeLogToFile(getApplicationContext(), "WidgetSync: 短信导入完成，已更新卡片, 数量=" + list.size());
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda64
            @Override // java.lang.Runnable
            public final void run() {
                // 原 lambda 方法在反编译产物中缺失，按语义刷新当前视图
                MainActivity.this.refreshViewData(MainActivity.this.currentView);
            }
        });
    }

    private ExpressItem parseSmsMessage(String message) {
        String strExtractCode;
        String strExtractCompany = ExpressUtil.extractCompany(this, message, "");
        if (strExtractCompany == null || (strExtractCode = ExpressUtil.extractCode(message)) == null) {
            return null;
        }
        String strExtractAddress = ExpressUtil.extractAddress(this, message);
        if (StringUtils.isEmpty(strExtractAddress)) {
            strExtractAddress = "未知的地址";
        }
        ExpressItem expressItem = new ExpressItem(strExtractAddress, strExtractCode, strExtractCompany);
        String strExtractDetailAddress = ExpressUtil.extractDetailAddress(message);
        if (strExtractDetailAddress != null) {
            expressItem.setDetailAddress(strExtractDetailAddress);
        }
        return expressItem;
    }

    private void groupItemsByDate(List<ExpressItem> items) {
        this.dateGroups.clear();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        HashMap map = new HashMap();
        for (ExpressItem expressItem : items) {
            ((List) map.computeIfAbsent(simpleDateFormat.format(expressItem.getDate()), new Function() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda22
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return MainActivity.lambda$groupItemsByDate$41((String) obj);
                }
            })).add(expressItem);
        }
        for (Object o : map.keySet()) {
            String str = (String) o;
            this.dateGroups.add(new DateGroup(str, (List) map.get(str)));
        }
        Collections.sort(this.dateGroups, new Comparator() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda33
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return ((DateGroup) obj2).getDate().compareTo(((DateGroup) obj).getDate());
            }
        });
    }

    static /* synthetic */ List lambda$groupItemsByDate$41(String str) {
        return new ArrayList();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        // 从「我的」返回时把底栏选中态拉回真实页面
        updateNavSelection(this.currentTab);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.updateReceiver, new IntentFilter("ACTION_EXPRESS_UPDATE"));
        syncWidgetOnAppResume();
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_SMS") == 0 && AgreementUtil.isAgreementAccepted(this)) {
            new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda47
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m179lambda$onResume$43$comsidutechexpressMainActivity();
                }
            }, 500L);
        }
        m154lambda$importExpressFromSMS$37$comsidutechexpressMainActivity();
        new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda48
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m180lambda$onResume$44$comsidutechexpressMainActivity();
            }
        }, 500L);
    }

    /* JADX INFO: renamed from: lambda$onResume$43$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m179lambda$onResume$43$comsidutechexpressMainActivity() {
        importExpressFromSMS(false);
    }

    /* JADX INFO: renamed from: lambda$onResume$44$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m180lambda$onResume$44$comsidutechexpressMainActivity() {
        if (SessionManager.isLogIn(this.preferences)) {
            checkVipStatus();
        }
    }

    private void checkVipStatus() {
        if (SessionManager.isLogIn(this.preferences)) {
            String planType = UserInfoUtil.getCurrentUserInfo(this).getPlanType();
            if (MemberType.ULTRA_MONTH.getCode().equals(planType) || MemberType.ULTRA_YEAR.getCode().equals(planType)) {
                int remainingDays = UserInfoUtil.getRemainingDays(this);
                if (remainingDays > 0) {
                    if (this.preferences.getBoolean("vip_expired_prompted", false)) {
                        this.preferences.edit().putBoolean("vip_expired_prompted", false).apply();
                    }
                } else {
                    if (remainingDays >= 0 || this.preferences.getBoolean("vip_expired_prompted", false)) {
                        return;
                    }
                    this.preferences.edit().putBoolean("vip_expired_prompted", true).apply();
                    showVipExpiredDialog();
                }
            }
        }
    }

    private void showVipExpiredDialog() {
        new AlertDialog.Builder(this).setTitle("会员已过期").setMessage("您的尊享会员已过期，请续费后继续享受完整功能。").setPositiveButton("去续费", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda17
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m205lambda$showVipExpiredDialog$45$comsidutechexpressMainActivity(dialogInterface, i);
            }
        }).setNegativeButton("稍后", (DialogInterface.OnClickListener) null).setCancelable(false).show();
    }

    /* JADX INFO: renamed from: lambda$showVipExpiredDialog$45$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m205lambda$showVipExpiredDialog$45$comsidutechexpressMainActivity(DialogInterface dialogInterface, int i) {
        Intent intent = new Intent(this, (Class<?>) MeActivity.class);
        intent.putExtra("target_tab", "vip");
        startActivity(intent);
    }

    private void showVipExpiringDialog(int remainingDays) {
        new AlertDialog.Builder(this).setTitle("会员即将到期").setMessage(remainingDays == 0 ? "您的尊享会员将于今天到期，请及时续费以免影响使用。" : "您的尊享会员将于" + remainingDays + "天后到期，请及时续费以免影响使用。").setPositiveButton("去续费", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda15
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m206lambda$showVipExpiringDialog$46$comsidutechexpressMainActivity(dialogInterface, i);
            }
        }).setNegativeButton("稍后", (DialogInterface.OnClickListener) null).setCancelable(false).show();
    }

    /* JADX INFO: renamed from: lambda$showVipExpiringDialog$46$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m206lambda$showVipExpiringDialog$46$comsidutechexpressMainActivity(DialogInterface dialogInterface, int i) {
        Intent intent = new Intent(this, (Class<?>) MeActivity.class);
        intent.putExtra("target_tab", "vip");
        startActivity(intent);
    }

    private void showVipPrompt(String message) {
        new AlertDialog.Builder(this).setTitle("会员提示").setMessage(message + "，免费领取会员享受完整功能").setPositiveButton("免费领取", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda57
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m207lambda$showVipPrompt$47$comsidutechexpressMainActivity(dialogInterface, i);
            }
        }).setNegativeButton("稍后再说", (DialogInterface.OnClickListener) null).setCancelable(false).show();
    }

    /* JADX INFO: renamed from: lambda$showVipPrompt$47$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m207lambda$showVipPrompt$47$comsidutechexpressMainActivity(DialogInterface dialogInterface, int i) {
        Intent intent = new Intent(this, (Class<?>) MeActivity.class);
        intent.putExtra("target_tab", "vip");
        startActivity(intent);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:17:0x0032  */
    private void refreshViewData(String viewType) {
        byte b;
        switch (viewType) {
            case "self_mark_calendar":
                b = 3;
                break;
            case "received":
                b = 1;
                break;
            case "address_group":
                b = 0;
                break;
            case "calendar":
                b = 2;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            if (this.addressGroupAdapter != null) {
                this.bottomActionBar.setVisibility(0);
                loadAddressGroupData();
                return;
            }
            return;
        }
        if (b == 1 && this.rvReceived != null) {
            loadReceivedGroupedData();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: refreshCurrentView, reason: merged with bridge method [inline-methods] */
    public void m154lambda$importExpressFromSMS$37$comsidutechexpressMainActivity() {
        switchToView(SharedPreferencesUtil.getLastView(this));
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.updateReceiver);
    }

    private void initViews() {
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.rvDateGroup);
        this.rvDateGroup = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.btnPending = (TextView) findViewById(R.id.seg_pending);
        this.cbSelectAll = (CheckBox) this.bottomActionBar.findViewById(R.id.cb_select_all);
        this.btnConfirmSign = (Button) this.bottomActionBar.findViewById(R.id.btn_confirm_sign);
        TextView textView = (TextView) findViewById(R.id.tv_select_all);
        this.tvSelectAll = textView;
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m159lambda$initViews$48$comsidutechexpressMainActivity(view);
            }
        });
        initConfirmButton();
        this.btnPending.setAlpha(1.0f);
        this.btnReceived.setAlpha(1.0f);
    }

    /* JADX INFO: renamed from: lambda$initViews$48$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m159lambda$initViews$48$comsidutechexpressMainActivity(View view) {
        selectAllItems(!this.cbSelectAll.isChecked());
    }

    private void initAdapter() {
        DateGroupAdapter dateGroupAdapter = new DateGroupAdapter(this.dateGroups);
        this.dateGroupAdapter = dateGroupAdapter;
        this.rvDateGroup.setAdapter(dateGroupAdapter);
        this.dateGroupAdapter.setOnGroupClickListener(new DateGroupAdapter.OnGroupClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda11
            @Override // com.sidutech.express.adapter.DateGroupAdapter.OnGroupClickListener
            public final void onGroupClick(int i) {
                MainActivity.this.m158lambda$initAdapter$49$comsidutechexpressMainActivity(i);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$initAdapter$49$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m158lambda$initAdapter$49$comsidutechexpressMainActivity(int i) {
        DateGroup dateGroup = this.dateGroups.get(i);
        dateGroup.setExpanded(!dateGroup.isExpanded());
        this.dateGroupAdapter.notifyItemChanged(i);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        ExpressItemDao expressItemDao = this.expressItemDao;
        if (expressItemDao != null) {
            expressItemDao.closeDB();
        }
        CalendarManager calendarManager = this.calendarManager;
        if (calendarManager != null) {
            calendarManager.destroy();
        }
        SelfMarkManager selfMarkManager = this.selfMarkManager;
        if (selfMarkManager != null) {
            selfMarkManager.destroy();
        }
    }

    private void initCalendarManager() {
        this.calendarManager = new CalendarManager(this, this.expressItemDao, new CalendarManager.CalendarListener() { // from class: com.sidutech.express.MainActivity.13
            @Override // com.sidutech.express.manager.CalendarManager.CalendarListener
            public void onCalendarViewCreated(View calendarView) {
            }

            @Override // com.sidutech.express.manager.CalendarManager.CalendarListener
            public void onMonthChanged() {
            }
        });
    }

    private void initSelfCalendarManager() {
        this.selfMarkManager = new SelfMarkManager(this, this.punchRecordDao, new SelfMarkManager.CalendarListener() { // from class: com.sidutech.express.MainActivity.14
            @Override // com.sidutech.express.manager.SelfMarkManager.CalendarListener
            public void onCalendarViewCreated(View calendarView) {
            }

            @Override // com.sidutech.express.manager.SelfMarkManager.CalendarListener
            public void onMonthChanged() {
            }

            @Override // com.sidutech.express.manager.SelfMarkManager.CalendarListener
            public void onPunchSuccess() {
            }
        });
    }

    private void showCalendarView() {
        clearContentContainer();
        this.contentContainer.setBackgroundColor(-1);
        this.contentContainer.setVisibility(0);
        this.txtEmpty.setVisibility(8);
        this.btnImport.setVisibility(8);
        this.btnFaq.setVisibility(8);
        try {
            if (this.calendarManager == null) {
                initCalendarManager();
            }
            View viewCreateCalendarView = this.calendarManager.createCalendarView();
            if (viewCreateCalendarView != null) {
                this.contentContainer.addView(viewCreateCalendarView);
            }
            SharedPreferencesUtil.saveLastView(this, VIEW_CALENDAR);
            setSelectedButtonForCalendar();
        } catch (Exception e) {
            Log.e("MainActivity", "加载日历视图失败", e);
            OutPutUtil.writeLogToFile(this, "加载日历视图失败" + e);
            Toast.makeText(this, "日历视图加载失败", 0).show();
            showAddressGroupView();
        }
    }

    private void showSelfMarkCalendarView() {
        clearContentContainer();
        this.contentContainer.setBackgroundColor(-1);
        this.contentContainer.setVisibility(0);
        this.txtEmpty.setVisibility(8);
        this.btnImport.setVisibility(8);
        this.btnFaq.setVisibility(8);
        try {
            if (this.selfMarkManager == null) {
                initSelfCalendarManager();
            }
            View viewCreateCalendarView = this.selfMarkManager.createCalendarView();
            if (viewCreateCalendarView != null) {
                this.contentContainer.addView(viewCreateCalendarView);
            }
            SharedPreferencesUtil.saveLastView(this, SELF_MARK_CALENDAR);
        } catch (Exception e) {
            Log.e("MainActivity", "加载打卡日历视图失败", e);
            OutPutUtil.writeLogToFile(this, "加载打卡日历视图失败" + e);
            Toast.makeText(this, "打卡日历视图加载失败", 0).show();
            showAddressGroupView();
        }
    }

    private void showIdentityCodeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择身份码");
        builder.setItems(new String[]{"淘宝身份码", "菜鸟出库码", "拼多多身份码"}, new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda54
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m190lambda$showIdentityCodeDialog$50$comsidutechexpressMainActivity(dialogInterface, i);
            }
        });
        builder.setNegativeButton("取消", (DialogInterface.OnClickListener) null);
        builder.show();
    }

    /* JADX INFO: renamed from: lambda$showIdentityCodeDialog$50$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m190lambda$showIdentityCodeDialog$50$comsidutechexpressMainActivity(DialogInterface dialogInterface, int i) {
        if (i == 0) {
            this.identityCodeHelper.openTaobaoIdentity();
        } else if (i == 1) {
            this.identityCodeHelper.openCainiaoIdentity();
        } else {
            if (i != 2) {
                return;
            }
            this.identityCodeHelper.openPddIdentity();
        }
    }

    private void showIdentityCodePopup(View anchorView) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(ContextCompat.getDrawable(this, R.drawable.popup_background));
        TextView textViewCreateIdentityOption = createIdentityOption("淘宝身份码", 0);
        TextView textViewCreateIdentityOption2 = createIdentityOption("菜鸟出库码", 0);
        TextView textViewCreateIdentityOption3 = createIdentityOption("拼多多身份码", 0);
        textViewCreateIdentityOption.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m191lambda$showIdentityCodePopup$51$comsidutechexpressMainActivity(view);
            }
        });
        textViewCreateIdentityOption2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda21
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m192lambda$showIdentityCodePopup$52$comsidutechexpressMainActivity(view);
            }
        });
        textViewCreateIdentityOption3.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda23
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m193lambda$showIdentityCodePopup$53$comsidutechexpressMainActivity(view);
            }
        });
        linearLayout.addView(textViewCreateIdentityOption);
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, 1));
        view.setBackgroundColor(ContextCompat.getColor(this, R.color.divider_gray));
        linearLayout.addView(view);
        linearLayout.addView(textViewCreateIdentityOption2);
        View view2 = new View(this);
        view2.setLayoutParams(new LinearLayout.LayoutParams(-1, 1));
        view2.setBackgroundColor(ContextCompat.getColor(this, R.color.divider_gray));
        linearLayout.addView(view2);
        linearLayout.addView(textViewCreateIdentityOption3);
        PopupWindow popupWindow = new PopupWindow((View) linearLayout, -2, -2, true);
        this.identityPopupWindow = popupWindow;
        popupWindow.setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.popup_background));
        this.identityPopupWindow.setElevation(8.0f);
        this.identityPopupWindow.setAnimationStyle(R.style.PopupAnimation);
        this.identityPopupWindow.showAsDropDown(anchorView, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$showIdentityCodePopup$51$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m191lambda$showIdentityCodePopup$51$comsidutechexpressMainActivity(View view) {
        this.identityCodeHelper.openTaobaoIdentity();
        this.identityPopupWindow.dismiss();
    }

    /* JADX INFO: renamed from: lambda$showIdentityCodePopup$52$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m192lambda$showIdentityCodePopup$52$comsidutechexpressMainActivity(View view) {
        this.identityCodeHelper.openCainiaoIdentity();
        this.identityPopupWindow.dismiss();
    }

    /* JADX INFO: renamed from: lambda$showIdentityCodePopup$53$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m193lambda$showIdentityCodePopup$53$comsidutechexpressMainActivity(View view) {
        this.identityCodeHelper.openPddIdentity();
        this.identityPopupWindow.dismiss();
    }

    private TextView createIdentityOption(String text, int iconRes) {
        Drawable drawable;
        TextView textView = new TextView(this);
        textView.setLayoutParams(new LinearLayout.LayoutParams(dip2px(120.0f), dip2px(48.0f)));
        textView.setText(text);
        textView.setTextSize(14.0f);
        textView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        textView.setGravity(16);
        textView.setPadding(dip2px(16.0f), 0, dip2px(16.0f), 0);
        if (iconRes != 0 && (drawable = ContextCompat.getDrawable(this, iconRes)) != null) {
            drawable.setBounds(0, 0, dip2px(20.0f), dip2px(20.0f));
            textView.setCompoundDrawables(drawable, null, null, null);
            textView.setCompoundDrawablePadding(dip2px(8.0f));
        }
        textView.setBackground(ContextCompat.getDrawable(this, R.drawable.scan_option_selector));
        return textView;
    }

    private void setupIdentityButton() {
        // M2：身份码已升级为底部主导航页，顶部图标入口取消（逻辑入口见 openTab(TAB_IDENTITY)）
    }

    /* JADX INFO: renamed from: lambda$setupIdentityButton$55$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m187lambda$setupIdentityButton$55$comsidutechexpressMainActivity(View view) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(100L).withEndAction(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda51
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m186lambda$setupIdentityButton$54$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$setupIdentityButton$54$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m186lambda$setupIdentityButton$54$comsidutechexpressMainActivity() {
        resetAllButtonStates();
        switchToView(VIEW_IDENTITY);
    }

    private void resetAllButtonStates() {
        applySegment(this.btnPending, false);
        applySegment(this.btnReceived, false);
        applySegment(this.btnCalendar, false);
    }


    /** 刷新摘要卡与分段角标：只读取既有 DAO 计数，不新增业务 */
    private void updateSummaryCard(int pendingCount) {
        if (this.tvSummaryPending != null) {
            this.tvSummaryPending.setText(String.valueOf(pendingCount));
        }
        if (this.tvSummaryMonth != null) {
            int monthCount = 0;
            try {
                monthCount = this.expressItemDao.getMonthReceivedCount();
            } catch (Exception e) {
                Log.e("MainActivity", "读取本月签收数失败", e);
            }
            this.tvSummaryMonth.setText(monthCount + " 件");
        }
        if (this.btnSignAll != null) {
            this.btnSignAll.setEnabled(pendingCount > 0);
            this.btnSignAll.setAlpha(pendingCount > 0 ? 1.0f : 0.45f);
        }
        if (this.btnPending != null) {
            this.btnPending.setText(pendingCount > 0 ? ("待取 " + pendingCount) : "待取");
        }
    }

    // ===================== M2 底部三导航 =====================

    private void setupBottomNav() {
        this.navPending = findViewById(R.id.app_nav_pending);
        this.navIdentity = findViewById(R.id.app_nav_identity);
        this.navMe = findViewById(R.id.app_nav_me);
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
        if (this.summaryCard != null) {
            this.summaryCard.setVisibility(pending ? View.VISIBLE : View.GONE);
        }
        View scan = findViewById(R.id.btn_scan);
        if (scan != null) {
            // 扫一扫是取件动作，只在待取页出现；身份码页保留纯浏览语义
            scan.setVisibility(pending ? View.VISIBLE : View.INVISIBLE);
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

    // ===== 列表滚动位置记忆（只影响观感，不改数据） =====

    private RecyclerView recyclerOf(String viewType) {
        if (VIEW_ADDRESS_GROUP.equals(viewType)) {
            return this.rvAddressGroup;
        }
        if (VIEW_RECEIVED.equals(viewType)) {
            return this.rvReceived;
        }
        return null;
    }

    private void captureScroll(String viewType) {
        RecyclerView rv = recyclerOf(viewType);
        if (rv == null || !(rv.getLayoutManager() instanceof LinearLayoutManager)) {
            return;
        }
        int position = ((LinearLayoutManager) rv.getLayoutManager()).findFirstVisibleItemPosition();
        if (position > 0) {
            this.scrollMemo.put(viewType, position);
        } else {
            this.scrollMemo.remove(viewType);
        }
    }

    private void restoreScroll(String viewType) {
        final Integer saved = this.scrollMemo.get(viewType);
        final RecyclerView rv = recyclerOf(viewType);
        if (saved == null || rv == null || rv.getAdapter() == null) {
            return;
        }
        final int target = Math.min(saved.intValue(), Math.max(0, rv.getAdapter().getItemCount() - 1));
        rv.post(new Runnable() {
            @Override // java.lang.Runnable
            public final void run() {
                rv.scrollToPosition(target);
            }
        });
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

    private void showManualAddDialog() {
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_manual_add, (ViewGroup) null);
        final EditText editText = (EditText) viewInflate.findViewById(R.id.et_address);
        final EditText editText2 = (EditText) viewInflate.findViewById(R.id.et_company);
        final EditText editText3 = (EditText) viewInflate.findViewById(R.id.et_pickup_code);
        final EditText editText4 = (EditText) viewInflate.findViewById(R.id.et_sms);
        final LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.btn_container);
        Button button = (Button) viewInflate.findViewById(R.id.btn_clear);
        Button button2 = (Button) viewInflate.findViewById(R.id.btn_submit);
        editText4.addTextChangedListener(new TextWatcher() { // from class: com.sidutech.express.MainActivity.15
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                if (!s.toString().trim().isEmpty()) {
                    linearLayout.setVisibility(0);
                } else {
                    linearLayout.setVisibility(8);
                }
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.lambda$showManualAddDialog$56(editText4, linearLayout, view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m197lambda$showManualAddDialog$57$comsidutechexpressMainActivity(editText4, editText2, editText3, editText, linearLayout, view);
            }
        });
        new AlertDialog.Builder(this).setTitle("手动添加快递").setView(viewInflate).setPositiveButton("保存", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m200lambda$showManualAddDialog$60$comsidutechexpressMainActivity(editText, editText2, editText3, editText4, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).create().show();
    }

    static /* synthetic */ void lambda$showManualAddDialog$56(EditText editText, LinearLayout linearLayout, View view) {
        editText.setText("");
        linearLayout.setVisibility(8);
    }

    /* JADX INFO: renamed from: lambda$showManualAddDialog$57$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m197lambda$showManualAddDialog$57$comsidutechexpressMainActivity(EditText editText, EditText editText2, EditText editText3, EditText editText4, LinearLayout linearLayout, View view) {
        String strTrim = editText.getText().toString().trim();
        if (strTrim.isEmpty()) {
            Toast.makeText(this, "请输入短信内容", 0).show();
        } else {
            autoFillFromSms(strTrim, editText2, editText3, editText4);
            linearLayout.setVisibility(8);
        }
    }

    /* JADX INFO: renamed from: lambda$showManualAddDialog$60$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m200lambda$showManualAddDialog$60$comsidutechexpressMainActivity(EditText editText, EditText editText2, EditText editText3, EditText editText4, DialogInterface dialogInterface, int i) {
        String strExtractDetailAddress;
        String strTrim = editText.getText().toString().trim();
        String strTrim2 = editText2.getText().toString().trim();
        String strTrim3 = editText3.getText().toString().trim();
        if (strTrim.isEmpty()) {
            Toast.makeText(this, "请填写取件地址", 0).show();
            return;
        }
        if (strTrim2.isEmpty()) {
            strTrim2 = "无";
        }
        if (strTrim3.isEmpty()) {
            strTrim3 = "无";
        }
        final ExpressItem expressItem = new ExpressItem(strTrim, strTrim3, strTrim2);
        expressItem.setRawSms(strTrim + "-" + strTrim2 + "-" + strTrim3);
        expressItem.setDate(new Date());
        expressItem.setReceived(false);
        String strTrim4 = editText4.getText().toString().trim();
        if (!strTrim4.isEmpty() && (strExtractDetailAddress = ExpressUtil.extractDetailAddress(strTrim4)) != null && !strExtractDetailAddress.isEmpty()) {
            expressItem.setDetailAddress(strExtractDetailAddress);
        }
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda46
            @Override // java.lang.Runnable
            public final void run() {
                try {
                    MainActivity.this.m199lambda$showManualAddDialog$59$comsidutechexpressMainActivity(expressItem);
                } catch (Throwable t) {
                    Log.e("MainActivity", "后台任务异常", t);
                }
        }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$showManualAddDialog$59$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m199lambda$showManualAddDialog$59$comsidutechexpressMainActivity(ExpressItem expressItem) throws Throwable {
        ArrayList arrayList = new ArrayList();
        arrayList.add(expressItem);
        this.expressItemDao.bulkInsert(arrayList);
        ExpressWidgetProvider.updateAllWidgets(this);
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m198lambda$showManualAddDialog$58$comsidutechexpressMainActivity();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$showManualAddDialog$58$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m198lambda$showManualAddDialog$58$comsidutechexpressMainActivity() {
        TextView textView = this.txtEmpty;
        if (textView != null) {
            textView.setVisibility(8);
        }
        if (VIEW_ADDRESS_GROUP.equals(SharedPreferencesUtil.getLastView(this))) {
            loadAddressGroupData();
        }
    }

    private void autoFillFromSms(String smsText, EditText etCompany, EditText etPickupCode, EditText etAddress) {
        boolean z;
        String strExtractCompany = ExpressUtil.extractCompany(this, smsText, "");
        String strExtractCode = ExpressUtil.extractCode(smsText);
        String strExtractAddress = ExpressUtil.extractAddress(this, smsText);
        boolean z2 = true;
        if (strExtractCompany != null) {
            etCompany.setText(strExtractCompany);
            z = true;
        } else {
            z = false;
        }
        if (strExtractCode != null) {
            etPickupCode.setText(strExtractCode);
            z = true;
        }
        if (strExtractAddress == null || "未知地址".equals(strExtractAddress)) {
            z2 = z;
        } else {
            etAddress.setText(strExtractAddress);
        }
        if (z2) {
            return;
        }
        Toast.makeText(this, "未能识别出有效信息，请检查短信格式", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLoginDialog() {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_login, (ViewGroup) null);
        bottomSheetDialog.setContentView(viewInflate);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tvPrivacyPolicyDialog);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.tvUserAgreementDialog);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda30
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m194lambda$showLoginDialog$61$comsidutechexpressMainActivity(view);
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda31
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m195lambda$showLoginDialog$62$comsidutechexpressMainActivity(view);
            }
        });
        Button button = (Button) viewInflate.findViewById(R.id.btnWechatLogin);
        Button button2 = (Button) viewInflate.findViewById(R.id.btnCancel);
        final CheckBox checkBox = (CheckBox) viewInflate.findViewById(R.id.cbAgreement);
        final TextView textView3 = (TextView) viewInflate.findViewById(R.id.tvAgreementPrompt);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda32
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m196lambda$showLoginDialog$63$comsidutechexpressMainActivity(checkBox, bottomSheetDialog, textView3, view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda34
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });
        bottomSheetDialog.show();
    }

    /* JADX INFO: renamed from: lambda$showLoginDialog$61$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m194lambda$showLoginDialog$61$comsidutechexpressMainActivity(View view) {
        String str = Constant.policy;
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", str);
        intent.putExtra("title", "隐私政策");
        startActivity(intent);
    }

    /* JADX INFO: renamed from: lambda$showLoginDialog$62$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m195lambda$showLoginDialog$62$comsidutechexpressMainActivity(View view) {
        String str = Constant.agreement;
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", str);
        intent.putExtra("title", "用户协议");
        startActivity(intent);
    }

    /* JADX INFO: renamed from: lambda$showLoginDialog$63$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m196lambda$showLoginDialog$63$comsidutechexpressMainActivity(CheckBox checkBox, BottomSheetDialog bottomSheetDialog, TextView textView, View view) {
        if (checkBox.isChecked()) {
            new WeChatLoginManager(this, URL.WECHAT_LOGIN, new AnonymousClass16()).sendWechatAuthRequest();
            bottomSheetDialog.dismiss();
        } else {
            textView.setVisibility(0);
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.MainActivity$16, reason: invalid class name */
    class AnonymousClass16 implements WeChatLoginManager.LoginCallback {
        AnonymousClass16() {
        }

        @Override // com.sidutech.express.WeChatLoginManager.LoginCallback
        public void onLoginSuccess(WxLoginRes res) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$16$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass16.this.m214lambda$onLoginSuccess$0$comsidutechexpressMainActivity$16();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onLoginSuccess$0$com-sidutech-express-MainActivity$16, reason: not valid java name */
        /* synthetic */ void m214lambda$onLoginSuccess$0$comsidutechexpressMainActivity$16() {
            Toast.makeText(MainActivity.this, "登录成功", 0).show();
            // 登录成功后重试短信导入（原 lambda 方法缺失，按语义直接复用入口）
            MainActivity.this.importExpressFromSMS(false);
        }

        /* JADX INFO: renamed from: lambda$onLoginFailure$1$com-sidutech-express-MainActivity$16, reason: not valid java name */
        /* synthetic */ void m213lambda$onLoginFailure$1$comsidutechexpressMainActivity$16(String str) {
            Toast.makeText(MainActivity.this, str, 0).show();
        }

        @Override // com.sidutech.express.WeChatLoginManager.LoginCallback
        public void onLoginFailure(final String errorMessage) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.MainActivity$16$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass16.this.m213lambda$onLoginFailure$1$comsidutechexpressMainActivity$16(errorMessage);
                }
            });
        }
    }

    private void syncWidgetOnAppResume() {
        new Thread(new Runnable() { // from class: com.sidutech.express.MainActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m208lambda$syncWidgetOnAppResume$65$comsidutechexpressMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$syncWidgetOnAppResume$65$com-sidutech-express-MainActivity, reason: not valid java name */
    /* synthetic */ void m208lambda$syncWidgetOnAppResume$65$comsidutechexpressMainActivity() {
        try {
            long lastRecordTime = this.expressItemDao.getLastRecordTime();
            int iHasUnreceivedItems = this.expressItemDao.hasUnreceivedItems();
            SharedPreferences sharedPreferences = getSharedPreferences("widget_sync", 0);
            long j = sharedPreferences.getLong("last_record_time", -1L);
            int i = sharedPreferences.getInt("pending_count", -1);
            if ((j == lastRecordTime && i == iHasUnreceivedItems) ? false : true) {
                sharedPreferences.edit().putLong("last_record_time", lastRecordTime).putInt("pending_count", iHasUnreceivedItems).apply();
                ExpressWidgetProvider.updateAllWidgets(this);
                OutPutUtil.writeLogToFile(this, "WidgetSync: APP启动同步，timeChanged=" + (j != lastRecordTime) + ", countChanged=" + (i != iHasUnreceivedItems) + ", pending=" + iHasUnreceivedItems);
            } else {
                OutPutUtil.writeLogToFile(this, "WidgetSync: 数据未变化，跳过卡片同步，pending=" + iHasUnreceivedItems);
            }
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "WidgetSync: 同步异常: " + e.getMessage());
        }
    }
}
