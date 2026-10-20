package com.sidutech.express;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.serverenity.InviteCodeReq;
import com.sidutech.express.serverenity.InviteCodeRes;
import com.sidutech.express.serverenity.InviteCountReq;
import com.sidutech.express.serverenity.InviteCountRes;
import com.sidutech.express.serverenity.ValidateInviteCodeReq;
import com.sidutech.express.serverenity.ValidateInviteCodeRes;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.URL;
import com.sidutech.express.util.UserIdUtil;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class InviteActivity extends AppCompatActivity {
    private Button btnInvite;
    private Button btnRefresh;
    private Button btnSubmitInvite;
    private EditText etInviteCode;
    private boolean isFetchingInvite = false;
    private AlertDialog loadingDialog;
    private TextView tvInviteProgress;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invite);
        initViews();
        initInviteViews();
        refreshInviteMsg();
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.InviteActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InviteActivity.this.m146lambda$onCreate$0$comsidutechexpressInviteActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-InviteActivity, reason: not valid java name */
    /* synthetic */ void m146lambda$onCreate$0$comsidutechexpressInviteActivity(View view) {
        finish();
    }

    private void initViews() {
        Button button = (Button) findViewById(R.id.btnInvite);
        this.btnInvite = button;
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.InviteActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InviteActivity.this.m145lambda$initViews$1$comsidutechexpressInviteActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$initViews$1$com-sidutech-express-InviteActivity, reason: not valid java name */
    /* synthetic */ void m145lambda$initViews$1$comsidutechexpressInviteActivity(View view) {
        fetchInviteCodeAndShare();
    }

    private void initInviteViews() {
        this.etInviteCode = (EditText) findViewById(R.id.etInviteCode);
        this.btnSubmitInvite = (Button) findViewById(R.id.btnSubmitInvite);
        this.tvInviteProgress = (TextView) findViewById(R.id.tvInviteProgress);
        this.btnRefresh = (Button) findViewById(R.id.btnRefresh);
        this.btnSubmitInvite.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.InviteActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InviteActivity.this.m143lambda$initInviteViews$2$comsidutechexpressInviteActivity(view);
            }
        });
        this.btnRefresh.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.InviteActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InviteActivity.this.m144lambda$initInviteViews$3$comsidutechexpressInviteActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$initInviteViews$2$com-sidutech-express-InviteActivity, reason: not valid java name */
    /* synthetic */ void m143lambda$initInviteViews$2$comsidutechexpressInviteActivity(View view) {
        submitInviteCode();
    }

    /* JADX INFO: renamed from: lambda$initInviteViews$3$com-sidutech-express-InviteActivity, reason: not valid java name */
    /* synthetic */ void m144lambda$initInviteViews$3$comsidutechexpressInviteActivity(View view) {
        refreshInviteCount(true);
    }

    private void refreshInviteMsg() {
        if (SessionManager.isLogIn(getSharedPreferences("config", 0))) {
            refreshInviteCount(false);
        }
    }

    private void refreshInviteCount(boolean isBtn) {
        SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        String string = sharedPreferences.getString("openid", "");
        if (isBtn) {
            if (!SessionManager.isLogIn(sharedPreferences)) {
                Toast.makeText(this, "请先登录", 0).show();
                return;
            } else if (TextUtils.isEmpty(string)) {
                Toast.makeText(this, "用户信息异常，请重新登录", 0).show();
                return;
            }
        }
        InviteCountReq inviteCountReq = new InviteCountReq();
        inviteCountReq.setOpenId(string);
        inviteCountReq.setAppId(Constant.appId);
        HttpUtils.asyncPost(URL.GET_INVITE_COUNT, JsonUtil.toJson(inviteCountReq), new AnonymousClass1());
    }

    /* JADX INFO: renamed from: com.sidutech.express.InviteActivity$1, reason: invalid class name */
    class AnonymousClass1 implements Callback {
        AnonymousClass1() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
            InviteActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.InviteActivity$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m147lambda$onFailure$0$comsidutechexpressInviteActivity$1();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-InviteActivity$1, reason: not valid java name */
        /* synthetic */ void m147lambda$onFailure$0$comsidutechexpressInviteActivity$1() {
            InviteActivity.this.dismissLoadingDialog();
            Toast.makeText(InviteActivity.this, "获取邀请信息失败", 0).show();
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            InviteActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.InviteActivity$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m148lambda$onResponse$1$comsidutechexpressInviteActivity$1(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-InviteActivity$1, reason: not valid java name */
        /* synthetic */ void m148lambda$onResponse$1$comsidutechexpressInviteActivity$1(String str) {
            InviteActivity.this.dismissLoadingDialog();
            try {
                InviteCountRes inviteCountRes = (InviteCountRes) JsonUtil.fromJson(str, InviteCountRes.class);
                if (inviteCountRes.isSuccess()) {
                    if (inviteCountRes.isAchieve()) {
                        InviteActivity.this.tvInviteProgress.setText("恭喜您获得畅享会员!");
                    } else {
                        InviteActivity.this.tvInviteProgress.setText("已邀请" + inviteCountRes.getCount() + "个用户");
                    }
                } else {
                    Toast.makeText(InviteActivity.this, "获取邀请信息失败: " + inviteCountRes.getMsg(), 0).show();
                }
            } catch (Exception unused) {
                Toast.makeText(InviteActivity.this, "解析邀请信息失败", 0).show();
            }
        }
    }

    private void submitInviteCode() {
        String strTrim = this.etInviteCode.getText().toString().trim();
        SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        if (!SessionManager.isLogIn(sharedPreferences)) {
            Toast.makeText(this, "请先登录", 0).show();
            return;
        }
        if (TextUtils.isEmpty(strTrim)) {
            Toast.makeText(this, "请输入邀请码", 0).show();
            return;
        }
        String string = sharedPreferences.getString("openid", "");
        if (TextUtils.isEmpty(string)) {
            Toast.makeText(this, "用户信息异常，请重新登录", 0).show();
            return;
        }
        showLoadingDialog("验证邀请码中...");
        ValidateInviteCodeReq validateInviteCodeReq = new ValidateInviteCodeReq();
        validateInviteCodeReq.setOpenId(string);
        validateInviteCodeReq.setInviteCode(strTrim);
        validateInviteCodeReq.setAppId(Constant.appId);
        HttpUtils.asyncPost(URL.VALIDATE_INVITE_CODE, JsonUtil.toJson(validateInviteCodeReq), new AnonymousClass2());
    }

    /* JADX INFO: renamed from: com.sidutech.express.InviteActivity$2, reason: invalid class name */
    class AnonymousClass2 implements Callback {
        AnonymousClass2() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
            InviteActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.InviteActivity$2$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m149lambda$onFailure$0$comsidutechexpressInviteActivity$2();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-InviteActivity$2, reason: not valid java name */
        /* synthetic */ void m149lambda$onFailure$0$comsidutechexpressInviteActivity$2() {
            InviteActivity.this.dismissLoadingDialog();
            Toast.makeText(InviteActivity.this, "网络请求失败", 0).show();
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            InviteActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.InviteActivity$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m150lambda$onResponse$1$comsidutechexpressInviteActivity$2(strString);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-InviteActivity$2, reason: not valid java name */
        /* synthetic */ void m150lambda$onResponse$1$comsidutechexpressInviteActivity$2(String str) {
            InviteActivity.this.dismissLoadingDialog();
            try {
                ValidateInviteCodeRes validateInviteCodeRes = (ValidateInviteCodeRes) JsonUtil.fromJson(str, ValidateInviteCodeRes.class);
                if (validateInviteCodeRes.isSuccess()) {
                    Toast.makeText(InviteActivity.this, "邀请码验证成功！", 0).show();
                } else {
                    Toast.makeText(InviteActivity.this, "验证失败：" + validateInviteCodeRes.getMsg(), 0).show();
                }
            } catch (Exception unused) {
                Toast.makeText(InviteActivity.this, "解析响应失败", 0).show();
            }
        }
    }

    private void fetchInviteCodeAndShare() {
        if (this.isFetchingInvite) {
            return;
        }
        String openId = UserIdUtil.getOpenId(this);
        if (TextUtils.isEmpty(openId)) {
            Toast.makeText(this, "请先登录", 0).show();
            return;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("invite_cache", 0);
        long j = sharedPreferences.getLong("last_saved_time", 0L);
        String string = sharedPreferences.getString("download_url", null);
        if (string != null && System.currentTimeMillis() - j < TimeUnit.DAYS.toMillis(3L)) {
            InviteCodeRes inviteCodeRes = new InviteCodeRes();
            inviteCodeRes.setDownLoadUrl(string);
            inviteCodeRes.setInviteCode(sharedPreferences.getString("invite_code", ""));
            shareApp(inviteCodeRes);
            return;
        }
        showLoadingDialog("正在生成邀请码...");
        this.isFetchingInvite = true;
        InviteCodeReq inviteCodeReq = new InviteCodeReq();
        inviteCodeReq.setOpenId(openId);
        inviteCodeReq.setAppId(Constant.appId);
        HttpUtils.asyncPost(URL.GET_INVITE_CODE, JsonUtil.toJson(inviteCodeReq), new AnonymousClass3(sharedPreferences));
    }

    /* JADX INFO: renamed from: com.sidutech.express.InviteActivity$3, reason: invalid class name */
    class AnonymousClass3 implements Callback {
        final /* synthetic */ SharedPreferences val$prefs;

        AnonymousClass3(final SharedPreferences val$prefs) {
            this.val$prefs = val$prefs;
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
            InviteActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.InviteActivity$3$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass3.this.m151lambda$onFailure$0$comsidutechexpressInviteActivity$3();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-InviteActivity$3, reason: not valid java name */
        /* synthetic */ void m151lambda$onFailure$0$comsidutechexpressInviteActivity$3() {
            InviteActivity.this.dismissLoadingDialog();
            InviteActivity.this.isFetchingInvite = false;
            Toast.makeText(InviteActivity.this, "获取邀请码失败", 0).show();
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            final String strString = response.body().string();
            InviteActivity inviteActivity = InviteActivity.this;
            final SharedPreferences sharedPreferences = this.val$prefs;
            inviteActivity.runOnUiThread(new Runnable() { // from class: com.sidutech.express.InviteActivity$3$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass3.this.m152lambda$onResponse$1$comsidutechexpressInviteActivity$3(strString, sharedPreferences);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-InviteActivity$3, reason: not valid java name */
        /* synthetic */ void m152lambda$onResponse$1$comsidutechexpressInviteActivity$3(String str, SharedPreferences sharedPreferences) {
            InviteActivity.this.dismissLoadingDialog();
            InviteActivity.this.isFetchingInvite = false;
            try {
                InviteCodeRes inviteCodeRes = (InviteCodeRes) JsonUtil.fromJson(str, InviteCodeRes.class);
                if (inviteCodeRes.isSuccess()) {
                    SharedPreferences.Editor editorEdit = sharedPreferences.edit();
                    editorEdit.putString("download_url", inviteCodeRes.getDownLoadUrl());
                    editorEdit.putString("invite_code", inviteCodeRes.getInviteCode());
                    editorEdit.putLong("last_saved_time", System.currentTimeMillis());
                    editorEdit.apply();
                    InviteActivity.this.shareApp(inviteCodeRes);
                } else {
                    Toast.makeText(InviteActivity.this, inviteCodeRes.getMsg(), 0).show();
                }
            } catch (Exception unused) {
                Toast.makeText(InviteActivity.this, "解析邀请码失败", 0).show();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareApp(InviteCodeRes res) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.TEXT", "取件婆婆App，告别取快递翻短信，帮砍一刀！\n\n从安卓应用市场搜索“取件婆婆”下载（华为，小米，荣耀，oppo，vivo，三星，应用宝） \n或者从以下链接下载：" + res.getDownLoadUrl() + "\n\n安装后从左上角进入，找到邀请用户得会员，输入邀请码，我们都能获得奖励！ \n我的邀请码：" + res.getInviteCode());
        intent.putExtra("android.intent.extra.SUBJECT", "分享应用");
        startActivity(Intent.createChooser(intent, "分享到"));
    }

    private void showLoadingDialog(String message) {
        dismissLoadingDialog();
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setMessage(message).setCancelable(false).create();
        this.loadingDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissLoadingDialog() {
        AlertDialog alertDialog = this.loadingDialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.loadingDialog.dismiss();
    }
}
