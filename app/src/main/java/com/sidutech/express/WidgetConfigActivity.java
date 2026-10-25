package com.sidutech.express;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.VipUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class WidgetConfigActivity extends AppCompatActivity {
    private static final int REQUEST_WIDGET_PICK = 1001;
    private LinearLayout mPreviewCard;
    private TextView mPreviewCount;
    private TextView mPreviewCountLabel;
    private TextView mPreviewQuote;
    private View mVipBadge;
    private static final String[] STYLE_QUOTES = {"", "", "", ""};
    private static int sWidgetConfigLaunchCount = 0;
    private static final int[][] STYLE_COLORS = {new int[]{-14776091, -1, -1510147}, new int[]{-16732991, -1, -2033670}, new int[]{-36797, -1, -3104}, new int[]{-12409355, -1, -1838339}};
    private int mAppWidgetId = 0;
    private int mSelectedStyle = 0;
    private int mPendingWidgetId = 0;

    /* JADX WARN: Code duplicated, block: B:17:0x0095  */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        boolean z = false;
        super.onCreate(savedInstanceState);
        setResult(0);
        setContentView(R.layout.activity_widget_config);
        setupBottomSheetWindow();
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        OutPutUtil.writeLogToFile(this, "WidgetDebug: intent extras=" + (extras != null ? extras.keySet().toString() : "null"));
        OutPutUtil.writeLogToFile(this, "WidgetDebug: action=" + intent.getAction());
        sWidgetConfigLaunchCount++;
        OutPutUtil.writeLogToFile(this, "WidgetDebug: sWidgetConfigLaunchCount=" + sWidgetConfigLaunchCount);
        OutPutUtil.writeLogToFile(this, "WidgetDebug: from_shortcut=" + (extras != null && extras.containsKey("from_shortcut")));
        if (extras != null) {
            int i = extras.getInt("appWidgetId", Integer.MIN_VALUE);
            this.mAppWidgetId = i;
            z = i != Integer.MIN_VALUE;
        }
        OutPutUtil.writeLogToFile(this, "WidgetDebug: onCreate, mAppWidgetId=" + this.mAppWidgetId + ", hasWidgetId=" + z);
        if (!z) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: 没有系统ID，使用requestPinAppWidget");
            this.mAppWidgetId = Integer.MIN_VALUE;
        } else {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: 有系统ID: " + this.mAppWidgetId);
        }
        if (!z && sWidgetConfigLaunchCount >= 2) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ 检测到循环启动(count=" + sWidgetConfigLaunchCount + ")，直接显示引导");
            sWidgetConfigLaunchCount = 0;
            initViews();
            updatePendingCount();
            showPermissionGuide();
            return;
        }
        initViews();
        updatePendingCount();
    }

    private void setupBottomSheetWindow() {
        Window window = getWindow();
        if (window != null) {
            window.setGravity(81);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.width = -1;
            attributes.height = (int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.8d);
            window.setAttributes(attributes);
        }
    }

    private void initViews() {
        ImageView imageView = (ImageView) findViewById(R.id.style_0);
        ImageView imageView2 = (ImageView) findViewById(R.id.style_1);
        ImageView imageView3 = (ImageView) findViewById(R.id.style_2);
        ImageView imageView4 = (ImageView) findViewById(R.id.style_3);
        this.mPreviewCard = (LinearLayout) findViewById(R.id.preview_card);
        this.mPreviewCount = (TextView) findViewById(R.id.widget_config_count);
        this.mPreviewCountLabel = (TextView) findViewById(R.id.widget_config_count_label);
        this.mPreviewQuote = (TextView) findViewById(R.id.preview_quote);
        this.mVipBadge = findViewById(R.id.vip_badge);
        setSelectedStyle(0);
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetConfigActivity.this.m318lambda$initViews$0$comsidutechexpressWidgetConfigActivity(view);
            }
        });
        imageView2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetConfigActivity.this.m319lambda$initViews$1$comsidutechexpressWidgetConfigActivity(view);
            }
        });
        imageView3.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetConfigActivity.this.m320lambda$initViews$2$comsidutechexpressWidgetConfigActivity(view);
            }
        });
        imageView4.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetConfigActivity.this.m321lambda$initViews$3$comsidutechexpressWidgetConfigActivity(view);
            }
        });
        ((Button) findViewById(R.id.btn_add_to_desktop)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetConfigActivity.this.m322lambda$initViews$4$comsidutechexpressWidgetConfigActivity(view);
            }
        });
        ((ImageView) findViewById(R.id.btn_back)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetConfigActivity.this.m323lambda$initViews$5$comsidutechexpressWidgetConfigActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$initViews$0$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m318lambda$initViews$0$comsidutechexpressWidgetConfigActivity(View view) {
        setSelectedStyle(0);
    }

    /* JADX INFO: renamed from: lambda$initViews$1$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m319lambda$initViews$1$comsidutechexpressWidgetConfigActivity(View view) {
        setSelectedStyle(1);
    }

    /* JADX INFO: renamed from: lambda$initViews$2$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m320lambda$initViews$2$comsidutechexpressWidgetConfigActivity(View view) {
        setSelectedStyle(2);
    }

    /* JADX INFO: renamed from: lambda$initViews$3$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m321lambda$initViews$3$comsidutechexpressWidgetConfigActivity(View view) {
        setSelectedStyle(3);
    }

    /* JADX INFO: renamed from: lambda$initViews$4$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m322lambda$initViews$4$comsidutechexpressWidgetConfigActivity(View view) {
        addWidget();
    }

    /* JADX INFO: renamed from: lambda$initViews$5$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m323lambda$initViews$5$comsidutechexpressWidgetConfigActivity(View view) {
        finish();
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0088  */
    private void setSelectedStyle(int style) {
        this.mSelectedStyle = style;
        ImageView imageView = (ImageView) findViewById(R.id.style_0);
        ImageView imageView2 = (ImageView) findViewById(R.id.style_1);
        ImageView imageView3 = (ImageView) findViewById(R.id.style_2);
        ImageView imageView4 = (ImageView) findViewById(R.id.style_3);
        imageView.setSelected(style == 0);
        imageView2.setSelected(style == 1);
        imageView3.setSelected(style == 2);
        imageView4.setSelected(style == 3);
        int[] iArr = STYLE_COLORS[style];
        this.mPreviewCount.setTextColor(iArr[0]);
        this.mPreviewCountLabel.setTextColor(iArr[0]);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(16.0f);
        gradientDrawable.setColor(iArr[2]);
        this.mPreviewCard.setBackground(gradientDrawable);
        if (style > 0) {
            String[] strArr = STYLE_QUOTES;
            if (style < strArr.length) {
                this.mPreviewQuote.setText(strArr[style]);
                this.mPreviewQuote.setVisibility(0);
                trySetXingkaiFont(this.mPreviewQuote);
            } else {
                this.mPreviewQuote.setVisibility(8);
            }
        } else {
            this.mPreviewQuote.setVisibility(8);
        }
        // 会员体系已关闭：不再显示 VIP 徽标
        this.mVipBadge.setVisibility(8);
    }

    private void trySetXingkaiFont(TextView textView) {
        try {
            try {
                textView.setTypeface(Typeface.create("行楷", 0));
            } catch (Exception unused) {
                textView.setTypeface(Typeface.create("华文行楷", 0));
            }
        } catch (Exception unused2) {
            textView.setTypeface(Typeface.create("serif", 0));
        }
    }

    private void updatePendingCount() {
        new Thread(new Runnable() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                WidgetConfigActivity.this.m331lambda$updatePendingCount$7$comsidutechexpressWidgetConfigActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$updatePendingCount$7$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m331lambda$updatePendingCount$7$comsidutechexpressWidgetConfigActivity() {
        final List<ExpressItem> allUnreceived = ExpressItemDao.getInstance(getApplicationContext()).getAllUnreceived();
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                WidgetConfigActivity.this.m330lambda$updatePendingCount$6$comsidutechexpressWidgetConfigActivity(allUnreceived);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$updatePendingCount$6$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m330lambda$updatePendingCount$6$comsidutechexpressWidgetConfigActivity(List list) {
        this.mPreviewCount.setText(String.valueOf(list.size()));
    }

    private void addWidget() {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: ===== addWidget() 开始 =====");
        OutPutUtil.writeLogToFile(this, "WidgetDebug: mAppWidgetId=" + this.mAppWidgetId + ", mSelectedStyle=" + this.mSelectedStyle);
        sWidgetConfigLaunchCount = 0;
        if (VipUtil.isVipExpired(this)) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: VIP权限检查失败");
            showVipRequiredDialog();
            return;
        }
        try {
            getSharedPreferences("widget_prefs", 0).edit().putInt("widget_style", this.mSelectedStyle).apply();
            OutPutUtil.writeLogToFile(this, "WidgetDebug: 样式已保存: " + this.mSelectedStyle);
            OutPutUtil.writeLogToFile(this, "WidgetDebug: 设备信息 - manufacturer=" + Build.MANUFACTURER.toLowerCase() + ", brand=" + Build.BRAND.toLowerCase() + ", model=" + Build.MODEL + ", sdk=" + Build.VERSION.SDK_INT);
            if (this.mAppWidgetId != Integer.MIN_VALUE) {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 使用系统分配ID -> addWidgetWithId()");
                addWidgetWithId();
            } else {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 无系统ID -> addWidgetByPin()");
                addWidgetByPin();
            }
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: addWidget异常: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            Toast.makeText(this, "添加失败: " + e.getMessage(), 0).show();
            finish();
        }
    }

    private void addWidgetWithId() {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: addWidgetWithId, mAppWidgetId=" + this.mAppWidgetId);
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        RemoteViews remoteViews = new RemoteViews(getPackageName(), R.layout.widget_express);
        fillWidgetViews(remoteViews);
        remoteViews.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 201326592));
        appWidgetManager.updateAppWidget(this.mAppWidgetId, remoteViews);
        Intent intent = new Intent();
        intent.putExtra("appWidgetId", this.mAppWidgetId);
        setResult(-1, intent);
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 小部件添加成功");
        Toast.makeText(this, "小部件已添加到桌面", 0).show();
        finish();
    }

    private void addWidgetByPin() {
        long[] jArr;
        OutPutUtil.writeLogToFile(this, "WidgetDebug: ===== addWidgetByPin() 开始 =====");
        final AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        final ComponentName componentName = new ComponentName(this, (Class<?>) ExpressWidgetProvider.class);
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        String lowerCase2 = Build.BRAND.toLowerCase();
        boolean zRequestPinAppWidget = false;
        boolean z = lowerCase.contains("xiaomi") || lowerCase.contains("redmi") || lowerCase.contains("mihyper");
        boolean z2 = lowerCase.contains("oppo") || lowerCase2.contains("realme") || lowerCase2.contains("oneplus");
        boolean z3 = lowerCase.contains("vivo") || lowerCase2.contains("iqoo");
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 设备判断 - isOppo=" + z2 + ", isXiaomi=" + z + ", isVivo=" + z3);
        OutPutUtil.writeLogToFile(this, "WidgetDebug: SDK版本=" + Build.VERSION.SDK_INT + ", AppWidgetManager.getInstance成功=" + (appWidgetManager != null));
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 当前已有小部件数量=" + appWidgetManager.getAppWidgetIds(componentName).length);
        Intent intent = new Intent(this, (Class<?>) WidgetAddedReceiver.class);
        intent.setAction("com.sidutech.express.WIDGET_ADDED");
        PendingIntent broadcast = PendingIntent.getBroadcast(this, 0, intent, 201326592);
        OutPutUtil.writeLogToFile(this, "WidgetDebug: PendingIntent创建成功");
        long jCurrentTimeMillis = System.currentTimeMillis();
        try {
            zRequestPinAppWidget = appWidgetManager.requestPinAppWidget(componentName, null, broadcast);
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: requestPinAppWidget抛异常: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        OutPutUtil.writeLogToFile(this, "WidgetDebug: requestPinAppWidget返回=" + zRequestPinAppWidget + ", 耗时=" + (System.currentTimeMillis() - jCurrentTimeMillis) + "ms");
        if (!zRequestPinAppWidget) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ requestPinAppWidget返回false");
            if (z2) {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: OPPO -> 直接显示引导");
                showPermissionGuide();
                return;
            } else if (z3) {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: vivo -> tryOppoPickWidget");
                tryOppoPickWidget(componentName);
                return;
            } else {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 其他设备 -> showPermissionGuide");
                showPermissionGuide();
                return;
            }
        }
        if (z2) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: OPPO上等待1秒后显示引导");
            new Handler().postDelayed(new Runnable() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    WidgetConfigActivity.this.m316lambda$addWidgetByPin$8$comsidutechexpressWidgetConfigActivity();
                }
            }, 1000L);
            return;
        }
        if (z3) {
            jArr = new long[]{800, 2000, 3500, 5000};
        } else {
            jArr = z ? new long[]{500, 1500, 3000, 5000, 7000} : new long[]{1000, 2500, 4000, 6000, 9000, 12000, 15000};
        }
        final long[] jArr2 = jArr;
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 开始等待小部件添加, 检查次数=" + jArr2.length + ", 超时=" + jArr2[jArr2.length - 1] + "ms");
        final boolean z4 = z2;
        final boolean z5 = z3;
        new Thread(new Runnable() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                WidgetConfigActivity.this.m315lambda$addWidgetByPin$11$comsidutechexpressWidgetConfigActivity(jArr2, appWidgetManager, componentName, z4, z5);
            }
        }, "WidgetCheckThread").start();
    }

    /* JADX INFO: renamed from: lambda$addWidgetByPin$8$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m316lambda$addWidgetByPin$8$comsidutechexpressWidgetConfigActivity() {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: OPPO 1秒超时，显示引导");
        showPermissionGuide();
    }

    /* JADX INFO: renamed from: lambda$addWidgetByPin$11$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m315lambda$addWidgetByPin$11$comsidutechexpressWidgetConfigActivity(long[] jArr, AppWidgetManager appWidgetManager, final ComponentName componentName, final boolean z, final boolean z2) {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 检查线程启动");
        int i = 0;
        while (i < jArr.length) {
            try {
                Thread.sleep(jArr[i]);
                int[] appWidgetIds = appWidgetManager.getAppWidgetIds(componentName);
                int i2 = i + 1;
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 检查#" + i2 + "/" + jArr.length + " (+" + jArr[i] + "ms): 小部件数量=" + appWidgetIds.length);
                if (appWidgetIds.length > 0) {
                    OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ 小部件已添加成功! ID=" + appWidgetIds[0]);
                    runOnUiThread(new Runnable() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda17
                        @Override // java.lang.Runnable
                        public final void run() {
                            WidgetConfigActivity.this.m317lambda$addWidgetByPin$9$comsidutechexpressWidgetConfigActivity();
                        }
                    });
                    return;
                }
                i = i2;
            } catch (InterruptedException unused) {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 检查线程被中断");
            }
        }
        OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ 等待超时，小部件未添加, 最终数量=" + appWidgetManager.getAppWidgetIds(componentName).length);
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                WidgetConfigActivity.this.m314lambda$addWidgetByPin$10$comsidutechexpressWidgetConfigActivity(z, z2, componentName);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$addWidgetByPin$9$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m317lambda$addWidgetByPin$9$comsidutechexpressWidgetConfigActivity() {
        Toast.makeText(this, "小部件已添加到桌面", 0).show();
        finish();
    }

    /* JADX INFO: renamed from: lambda$addWidgetByPin$10$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m314lambda$addWidgetByPin$10$comsidutechexpressWidgetConfigActivity(boolean z, boolean z2, ComponentName componentName) {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 按设备类型走兜底方案 (isOppo=" + z + ", isVivo=" + z2 + ")");
        if (!z && !z2) {
            showPermissionGuide();
        } else if (z) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: OPPO -> 直接显示引导");
            showPermissionGuide();
        } else {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: vivo -> tryOppoPickWidget");
            tryOppoPickWidget(componentName);
        }
    }

    private void tryOppoPickWidget(ComponentName provider) {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: ===== tryOppoPickWidget() 开始 =====");
        if (Build.MANUFACTURER.toLowerCase().contains("oppo")) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: OPPO设备 - 跳过APPWIDGET_PICK(会死循环)，直接显示引导");
            showPermissionGuide();
            return;
        }
        try {
            Intent intent = new Intent("android.appwidget.action.APPWIDGET_PICK");
            OutPutUtil.writeLogToFile(this, "WidgetDebug: vivo设备 - 尝试APPWIDGET_PICK");
            startActivityForResult(intent, 1001);
            OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ 已启动APPWIDGET_PICK");
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: vivo APPWIDGET_PICK异常: " + e.getMessage());
            showPermissionGuide();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        OutPutUtil.writeLogToFile(this, "WidgetDebug: ===== onActivityResult ===== requestCode=" + requestCode + ", resultCode=" + resultCode + ", data=" + (data != null ? data.toString() : "null"));
        if (requestCode == 1001) {
            if (resultCode == -1 && data != null) {
                int intExtra = data.getIntExtra("appWidgetId", 0);
                OutPutUtil.writeLogToFile(this, "WidgetDebug: PICK返回widgetId=" + intExtra + ", INVALID=0");
                if (intExtra != 0) {
                    this.mPendingWidgetId = intExtra;
                    OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ PICK成功! widgetId=" + intExtra);
                    try {
                        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
                        RemoteViews remoteViews = new RemoteViews(getPackageName(), R.layout.widget_express);
                        fillWidgetViews(remoteViews);
                        remoteViews.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 201326592));
                        appWidgetManager.updateAppWidget(intExtra, remoteViews);
                        OutPutUtil.writeLogToFile(this, "WidgetDebug: 小部件内容已更新");
                        getSharedPreferences("widget_prefs", 0).edit().putInt("widget_style", this.mSelectedStyle).apply();
                        OutPutUtil.writeLogToFile(this, "WidgetDebug: 样式已保存");
                        Toast.makeText(this, "小部件已添加到桌面", 0).show();
                        finish();
                        return;
                    } catch (Exception e) {
                        OutPutUtil.writeLogToFile(this, "WidgetDebug: PICK更新小部件异常: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                    }
                } else {
                    OutPutUtil.writeLogToFile(this, "WidgetDebug: PICK返回INVALID_ID，用户可能取消了选择");
                }
            } else {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: PICK resultCode!=-1 (resultCode=" + resultCode + ")或data为null");
            }
            OutPutUtil.writeLogToFile(this, "WidgetDebug: ★ PICK流程结束，显示引导");
            showPermissionGuide();
        }
    }

    private void showVipRequiredDialog() {
        new AlertDialog.Builder(this).setTitle("会员专享风格").setMessage("开通会员可以使用此风格").setPositiveButton("去开通", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda9
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetConfigActivity.this.m329lambda$showVipRequiredDialog$12$comsidutechexpressWidgetConfigActivity(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).setCancelable(true).show();
    }

    /* JADX INFO: renamed from: lambda$showVipRequiredDialog$12$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m329lambda$showVipRequiredDialog$12$comsidutechexpressWidgetConfigActivity(DialogInterface dialogInterface, int i) {
        try {
            startActivity(new Intent(this, (Class<?>) VipActivity.class));
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "打开会员页面失败: " + e.getMessage());
            Toast.makeText(this, "会员页面暂不可用", 0).show();
        }
    }

    private void showPermissionGuide() {
        String str;
        String str2;
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        String lowerCase2 = Build.BRAND.toLowerCase();
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 设备制造商: " + lowerCase + ", brand: " + lowerCase2);
        final boolean z = lowerCase.contains("xiaomi") || lowerCase.contains("redmi") || lowerCase.contains("mihyper");
        boolean z2 = lowerCase.contains("oppo") || lowerCase2.contains("realme") || lowerCase2.contains("oneplus");
        if (z2 || (lowerCase.contains("vivo") || lowerCase2.contains("iqoo"))) {
            new AlertDialog.Builder(this).setTitle("添加到桌面").setMessage(z2 ? "ColorOS限制自动添加，请手动添加：\n\n长按桌面 → 小部件/卡片→ 插件 → 取取" : "系统限制自动添加，请手动添加：\n\n长按桌面 → 小部件/卡片→ 插件 → 取取").setPositiveButton("去添加", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda12
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    WidgetConfigActivity.this.m324lambda$showPermissionGuide$13$comsidutechexpressWidgetConfigActivity(dialogInterface, i);
                }
            }).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda13
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    WidgetConfigActivity.this.m325lambda$showPermissionGuide$14$comsidutechexpressWidgetConfigActivity(dialogInterface, i);
                }
            }).setCancelable(true).show();
            return;
        }
        if (z) {
            str = "小米手机权限设置";
            str2 = "小米手机需要手动开启\"桌面快捷方式\"权限才能自动添加小部件：\n\n1. 点击下方\"去授权\"按钮\n2. 在权限管理中找到\"桌面快捷方式\"\n3. 开启取取的权限\n4. 返回到本页面，重新点击\"添加到桌面\"";
        } else {
            str = "添加小部件提示";
            str2 = "自动添加小部件失败，您可以尝试以下方法：\n\n方法1：点击\"去设置\"，开启相关权限\n方法2：手动添加 - 长按桌面→小部件→取件提醒";
        }
        new AlertDialog.Builder(this).setTitle(str).setMessage(str2).setCancelable(true).setPositiveButton(z ? "去授权" : "去设置", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda14
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetConfigActivity.this.m326lambda$showPermissionGuide$15$comsidutechexpressWidgetConfigActivity(z, dialogInterface, i);
            }
        }).setNegativeButton("手动添加", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda15
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetConfigActivity.this.m327lambda$showPermissionGuide$16$comsidutechexpressWidgetConfigActivity(dialogInterface, i);
            }
        }).setNeutralButton("取消", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.WidgetConfigActivity$$ExternalSyntheticLambda16
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetConfigActivity.this.m328lambda$showPermissionGuide$17$comsidutechexpressWidgetConfigActivity(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: renamed from: lambda$showPermissionGuide$13$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m324lambda$showPermissionGuide$13$comsidutechexpressWidgetConfigActivity(DialogInterface dialogInterface, int i) {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: OPPO用户点击去添加，回到桌面");
        try {
            Intent intent = new Intent("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.HOME");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(this, "请按Home键回到桌面", 0).show();
        }
        finish();
    }

    /* JADX INFO: renamed from: lambda$showPermissionGuide$14$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m325lambda$showPermissionGuide$14$comsidutechexpressWidgetConfigActivity(DialogInterface dialogInterface, int i) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$showPermissionGuide$15$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m326lambda$showPermissionGuide$15$comsidutechexpressWidgetConfigActivity(boolean z, DialogInterface dialogInterface, int i) {
        try {
            if (z) {
                openXiaomiPermissionSettings();
            } else {
                openAppDetailsSettings();
            }
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "跳转设置失败: " + e.getMessage());
            Toast.makeText(this, "请手动添加小部件", 0).show();
            finish();
        }
    }

    /* JADX INFO: renamed from: lambda$showPermissionGuide$16$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m327lambda$showPermissionGuide$16$comsidutechexpressWidgetConfigActivity(DialogInterface dialogInterface, int i) {
        Toast.makeText(this, "长按桌面→小部件→取件提醒", 1).show();
        finish();
    }

    /* JADX INFO: renamed from: lambda$showPermissionGuide$17$com-sidutech-express-WidgetConfigActivity, reason: not valid java name */
    /* synthetic */ void m328lambda$showPermissionGuide$17$comsidutechexpressWidgetConfigActivity(DialogInterface dialogInterface, int i) {
        finish();
    }

    private void openXiaomiPermissionSettings() {
        OutPutUtil.writeLogToFile(this, "WidgetDebug: 尝试打开小米权限设置");
        try {
            Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
            intent.putExtra("extra_pkgname", getPackageName());
            intent.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity"));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            OutPutUtil.writeLogToFile(this, "WidgetDebug: 成功打开小米权限编辑器");
            Toast.makeText(this, "请找到并开启\"桌面快捷方式\"权限", 1).show();
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(this, "WidgetDebug: MIUI权限编辑器不可用: " + e.getMessage());
            try {
                Intent intent2 = new Intent("miui.intent.action.APP_PERMISSIONS");
                intent2.putExtra("extra_pkgname", getPackageName());
                intent2.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.permissions.AppPermissionsEditorActivity"));
                intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent2);
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 成功打开HyperOS权限页");
                Toast.makeText(this, "请找到并开启\"桌面快捷方式\"权限", 1).show();
            } catch (Exception e2) {
                OutPutUtil.writeLogToFile(this, "WidgetDebug: HyperOS权限页不可用: " + e2.getMessage());
                OutPutUtil.writeLogToFile(this, "WidgetDebug: 使用通用应用详情页");
                openAppDetailsSettings();
                Toast.makeText(this, "进入权限管理→开启\"桌面快捷方式\"", 1).show();
            }
        }
    }

    private void openAppDetailsSettings() {
        Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void fillWidgetViews(RemoteViews views) {
        views.setInt(R.id.widget_root, "setBackgroundResource", new int[]{R.drawable.widget_style_0, R.drawable.widget_style_1, R.drawable.widget_style_3, R.drawable.widget_style_2}[this.mSelectedStyle]);
        List<ExpressItem> allUnreceived = ExpressItemDao.getInstance(getApplicationContext()).getAllUnreceived();
        views.setTextViewText(R.id.widget_title, "取取");
        views.setTextViewText(R.id.widget_count, String.valueOf(allUnreceived.size()));
        CharSequence[] charSequenceArr = {"", "", "", ""};
        int i = this.mSelectedStyle;
        if (i > 0 && i < 4) {
            views.setTextViewText(R.id.widget_quote, charSequenceArr[i]);
            views.setViewVisibility(R.id.widget_quote, 0);
        } else {
            views.setViewVisibility(R.id.widget_quote, 8);
        }
        if (allUnreceived.isEmpty()) {
            views.setViewVisibility(R.id.widget_empty, 0);
            views.setViewVisibility(R.id.widget_list, 8);
            return;
        }
        views.setViewVisibility(R.id.widget_empty, 8);
        views.setViewVisibility(R.id.widget_list, 0);
        int iMin = Math.min(allUnreceived.size(), 3);
        for (int i2 = 0; i2 < iMin; i2++) {
            ExpressItem expressItem = allUnreceived.get(i2);
            RemoteViews remoteViews = new RemoteViews(getPackageName(), R.layout.item_widget_express);
            String address = expressItem.getAddress();
            if (address == null) {
                address = "";
            }
            if (address.length() > 12) {
                address = address.substring(0, 12) + "…";
            }
            remoteViews.setTextViewText(R.id.widget_item_company, address);
            remoteViews.setTextViewText(R.id.widget_item_code, expressItem.getPickupCode());
            Intent intent = new Intent(this, (Class<?>) ExpressWidgetProvider.class);
            intent.setAction(ExpressWidgetProvider.ACTION_WIDGET_CHECK);
            intent.putExtra(ExpressWidgetProvider.EXTRA_ITEM_ID, expressItem.getId());
            int i3 = this.mAppWidgetId;
            if (i3 != Integer.MIN_VALUE) {
                intent.putExtra("appWidgetId", i3);
            }
            remoteViews.setOnClickPendingIntent(R.id.widget_item_check, PendingIntent.getBroadcast(this, (int) expressItem.getId(), intent, 201326592));
            views.addView(R.id.widget_list, remoteViews);
        }
    }
}
