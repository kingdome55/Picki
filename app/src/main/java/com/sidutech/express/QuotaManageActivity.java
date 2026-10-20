package com.sidutech.express;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.sidutech.express.advise.RewardVideoAdManager;
import com.sidutech.express.dao.MonthlyQuotaDao;
import com.sidutech.express.util.UserIdUtil;
import com.sidutech.express.util.UserInfoUtil;

/* JADX INFO: loaded from: classes2.dex */
public class QuotaManageActivity extends AppCompatActivity {
    private static final String TAG = "QuotaManageActivity";
    private Button btnUpgradeQuota;
    private BroadcastReceiver quotaUpdateReceiver = new AnonymousClass1();
    private RewardVideoAdManager rewardVideoAdManager;
    private TextView tvBigQuotaNumber;
    private TextView tvNewUserHint;
    private TextView tvRemainingQuota;
    private TextView tvUsedQuota;
    private TextView tvVideoNote;

    /* JADX INFO: renamed from: com.sidutech.express.QuotaManageActivity$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        AnonymousClass1() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            QuotaManageActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m280lambda$onReceive$0$comsidutechexpressQuotaManageActivity$1();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onReceive$0$com-sidutech-express-QuotaManageActivity$1, reason: not valid java name */
        /* synthetic */ void m280lambda$onReceive$0$comsidutechexpressQuotaManageActivity$1() {
            QuotaManageActivity.this.updateQuotaInfo();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quota_manage);
        initViews();
        initRewardVideoAd();
        updateQuotaInfo();
        setupListeners();
    }

    private void initViews() {
        ((ImageButton) findViewById(R.id.btnBack)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.QuotaManageActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                QuotaManageActivity.this.m276lambda$initViews$0$comsidutechexpressQuotaManageActivity(view);
            }
        });
        this.tvBigQuotaNumber = (TextView) findViewById(R.id.tvBigQuotaNumber);
        this.tvUsedQuota = (TextView) findViewById(R.id.tvUsedQuota);
        this.tvRemainingQuota = (TextView) findViewById(R.id.tvRemainingQuota);
        this.tvNewUserHint = (TextView) findViewById(R.id.tvNewUserHint);
        this.btnUpgradeQuota = (Button) findViewById(R.id.btnUpgradeQuota);
        this.tvVideoNote = (TextView) findViewById(R.id.tvVideoNote);
    }

    /* JADX INFO: renamed from: lambda$initViews$0$com-sidutech-express-QuotaManageActivity, reason: not valid java name */
    /* synthetic */ void m276lambda$initViews$0$comsidutechexpressQuotaManageActivity(View view) {
        finish();
    }

    private void setupListeners() {
        this.btnUpgradeQuota.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.QuotaManageActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                QuotaManageActivity.this.m277lambda$setupListeners$1$comsidutechexpressQuotaManageActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupListeners$1$com-sidutech-express-QuotaManageActivity, reason: not valid java name */
    /* synthetic */ void m277lambda$setupListeners$1$comsidutechexpressQuotaManageActivity(View view) {
        if (TextUtils.isEmpty(UserIdUtil.getOpenId(this))) {
            Toast.makeText(this, "请先登录", 0).show();
            return;
        }
        if (UserInfoUtil.isValidVip(this)) {
            Toast.makeText(this, "VIP用户无限额度，无需额外获取", 0).show();
            return;
        }
        RewardVideoAdManager rewardVideoAdManager = this.rewardVideoAdManager;
        if (rewardVideoAdManager != null) {
            rewardVideoAdManager.loadRewardVideoAd();
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.QuotaManageActivity$2, reason: invalid class name */
    class AnonymousClass2 implements RewardVideoAdManager.RewardAdListener {
        AnonymousClass2() {
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onAdLoaded() {
            QuotaManageActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$2$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m282lambda$onAdLoaded$0$comsidutechexpressQuotaManageActivity$2();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAdLoaded$0$com-sidutech-express-QuotaManageActivity$2, reason: not valid java name */
        /* synthetic */ void m282lambda$onAdLoaded$0$comsidutechexpressQuotaManageActivity$2() {
            if (QuotaManageActivity.this.rewardVideoAdManager != null) {
                QuotaManageActivity.this.rewardVideoAdManager.showRewardVideoAd(QuotaManageActivity.this);
            }
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onDailyLimitReached(final int limit) {
            QuotaManageActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m283lambda$onDailyLimitReached$1$comsidutechexpressQuotaManageActivity$2(limit);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDailyLimitReached$1$com-sidutech-express-QuotaManageActivity$2, reason: not valid java name */
        /* synthetic */ void m283lambda$onDailyLimitReached$1$comsidutechexpressQuotaManageActivity$2(int i) {
            Toast.makeText(QuotaManageActivity.this, "今日观看次数已达上限（" + i + "次），明天再来吧", 1).show();
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onAdLoadFailed(final String errorMsg) {
            QuotaManageActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$2$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m281lambda$onAdLoadFailed$2$comsidutechexpressQuotaManageActivity$2(errorMsg);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAdLoadFailed$2$com-sidutech-express-QuotaManageActivity$2, reason: not valid java name */
        /* synthetic */ void m281lambda$onAdLoadFailed$2$comsidutechexpressQuotaManageActivity$2(String str) {
            if ("VIP用户无限额度，无需额外获取".equals(str)) {
                return;
            }
            Toast.makeText(QuotaManageActivity.this, "广告加载失败: " + str, 0).show();
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onAdShow() {
            Log.d(QuotaManageActivity.TAG, "广告开始展示");
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onAdClick() {
            Log.d(QuotaManageActivity.TAG, "广告被点击");
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onAdClose() {
            Log.d(QuotaManageActivity.TAG, "广告关闭");
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onRewardSuccess(final int rewardCount) {
            QuotaManageActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$2$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m285lambda$onRewardSuccess$3$comsidutechexpressQuotaManageActivity$2(rewardCount);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onRewardSuccess$3$com-sidutech-express-QuotaManageActivity$2, reason: not valid java name */
        /* synthetic */ void m285lambda$onRewardSuccess$3$comsidutechexpressQuotaManageActivity$2(int i) {
            QuotaManageActivity.this.updateQuotaInfo();
            Toast.makeText(QuotaManageActivity.this, "恭喜获得" + i + "次免费额度！", 1).show();
        }

        @Override // com.sidutech.express.advise.RewardVideoAdManager.RewardAdListener
        public void onRewardFailed(final String reason) {
            QuotaManageActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$2$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m284lambda$onRewardFailed$4$comsidutechexpressQuotaManageActivity$2(reason);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onRewardFailed$4$com-sidutech-express-QuotaManageActivity$2, reason: not valid java name */
        /* synthetic */ void m284lambda$onRewardFailed$4$comsidutechexpressQuotaManageActivity$2(String str) {
            Toast.makeText(QuotaManageActivity.this, "奖励发放失败: " + str, 0).show();
        }
    }

    private void initRewardVideoAd() {
        RewardVideoAdManager rewardVideoAdManager = new RewardVideoAdManager(this);
        this.rewardVideoAdManager = rewardVideoAdManager;
        rewardVideoAdManager.setRewardAdListener(new AnonymousClass2());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateQuotaInfo() {
        if (TextUtils.isEmpty(UserIdUtil.getOpenId(this))) {
            this.tvUsedQuota.setText("登录后查看额度");
            this.tvRemainingQuota.setText("请先登录");
            this.tvBigQuotaNumber.setText("?");
            this.tvRemainingQuota.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
            return;
        }
        if (UserInfoUtil.isValidVip(this)) {
            this.tvUsedQuota.setText("无限额度");
            this.tvRemainingQuota.setText("无限制");
            this.tvBigQuotaNumber.setText("∞");
            this.tvNewUserHint.setVisibility(8);
            this.tvVideoNote.setVisibility(8);
            this.tvRemainingQuota.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
            return;
        }
        this.tvNewUserHint.setVisibility(0);
        this.tvVideoNote.setVisibility(0);
        new Thread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                QuotaManageActivity.this.m279lambda$updateQuotaInfo$3$comsidutechexpressQuotaManageActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$updateQuotaInfo$3$com-sidutech-express-QuotaManageActivity, reason: not valid java name */
    /* synthetic */ void m279lambda$updateQuotaInfo$3$comsidutechexpressQuotaManageActivity() {
        try {
            MonthlyQuotaDao monthlyQuotaDao = MonthlyQuotaDao.getInstance(this);
            final int totalQuota = monthlyQuotaDao.getTotalQuota();
            final int currentMonthSignedCount = monthlyQuotaDao.getCurrentMonthSignedCount();
            final int remainingQuota = monthlyQuotaDao.getRemainingQuota();
            runOnUiThread(new Runnable() { // from class: com.sidutech.express.QuotaManageActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    QuotaManageActivity.this.m278lambda$updateQuotaInfo$2$comsidutechexpressQuotaManageActivity(remainingQuota, currentMonthSignedCount, totalQuota);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "查询月度签收数量失败", e);
        }
    }

    /* JADX INFO: renamed from: lambda$updateQuotaInfo$2$com-sidutech-express-QuotaManageActivity, reason: not valid java name */
    /* synthetic */ void m278lambda$updateQuotaInfo$2$comsidutechexpressQuotaManageActivity(int i, int i2, int i3) {
        this.tvBigQuotaNumber.setText(String.valueOf(i));
        this.tvUsedQuota.setText("已使用" + i2 + "/" + i3);
        this.tvRemainingQuota.setText(i + "条剩余");
        if (i <= 0) {
            int color = ContextCompat.getColor(this, android.R.color.holo_red_dark);
            this.tvRemainingQuota.setTextColor(color);
            this.tvBigQuotaNumber.setTextColor(color);
        } else {
            this.tvBigQuotaNumber.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        updateQuotaInfo();
        LocalBroadcastManager.getInstance(this).registerReceiver(this.quotaUpdateReceiver, new IntentFilter("ACTION_QUOTA_UPDATED"));
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.quotaUpdateReceiver);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        RewardVideoAdManager rewardVideoAdManager = this.rewardVideoAdManager;
        if (rewardVideoAdManager != null) {
            rewardVideoAdManager.destroy();
            this.rewardVideoAdManager = null;
        }
    }
}
