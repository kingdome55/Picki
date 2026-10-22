package com.sidutech.express;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.ToastUtil;

/* JADX INFO: loaded from: classes2.dex */
public class AgreementActivity extends AppCompatActivity {
    private static final String AGREEMENT_ACCEPTED = "agreement_accepted";
    private static final String PREFS_NAME = "app_prefs";

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isAgreementAccepted()) {
            initializeSDKsAndProceed();
        } else {
            showAgreementDialog();
        }
    }

    private boolean isAgreementAccepted() {
        return getSharedPreferences(PREFS_NAME, 0).getBoolean(AGREEMENT_ACCEPTED, false);
    }

    private void showAgreementDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_agreement, (ViewGroup) null);
        builder.setView(viewInflate);
        builder.setCancelable(false);
        final CheckBox checkBox = (CheckBox) viewInflate.findViewById(R.id.cbAgreement);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tvPrivacyPolicy);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.tvUserAgreement);
        TextView button = (TextView) viewInflate.findViewById(R.id.btnAgree);
        final AlertDialog alertDialogCreate = builder.create();
        if (alertDialogCreate.getWindow() != null) {
            // 圆角由 bg_dialog_surface 负责，窗口背景透明，避免露出白方角
            alertDialogCreate.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AgreementActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AgreementActivity.this.m117lambda$showAgreementDialog$0$comsidutechexpressAgreementActivity(view);
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AgreementActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AgreementActivity.this.m118lambda$showAgreementDialog$1$comsidutechexpressAgreementActivity(view);
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AgreementActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AgreementActivity.this.m119lambda$showAgreementDialog$2$comsidutechexpressAgreementActivity(checkBox, alertDialogCreate, view);
            }
        });
        ((TextView) viewInflate.findViewById(R.id.btnDisagree)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AgreementActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AgreementActivity.this.m120lambda$showAgreementDialog$3$comsidutechexpressAgreementActivity(view);
            }
        });
        alertDialogCreate.show();
    }

    /* JADX INFO: renamed from: lambda$showAgreementDialog$0$com-sidutech-express-AgreementActivity, reason: not valid java name */
    /* synthetic */ void m117lambda$showAgreementDialog$0$comsidutechexpressAgreementActivity(View view) {
        openWebView(Constant.policy, "隐私政策");
    }

    /* JADX INFO: renamed from: lambda$showAgreementDialog$1$com-sidutech-express-AgreementActivity, reason: not valid java name */
    /* synthetic */ void m118lambda$showAgreementDialog$1$comsidutechexpressAgreementActivity(View view) {
        openWebView(Constant.agreement, "用户协议");
    }

    /* JADX INFO: renamed from: lambda$showAgreementDialog$2$com-sidutech-express-AgreementActivity, reason: not valid java name */
    /* synthetic */ void m119lambda$showAgreementDialog$2$comsidutechexpressAgreementActivity(CheckBox checkBox, AlertDialog alertDialog, View view) {
        if (checkBox.isChecked()) {
            saveAgreementStatus(true);
            alertDialog.dismiss();
            initializeSDKsAndProceed();
            return;
        }
        ToastUtil.show(this, "请阅读并同意协议");
    }

    /* JADX INFO: renamed from: lambda$showAgreementDialog$3$com-sidutech-express-AgreementActivity, reason: not valid java name */
    /* synthetic */ void m120lambda$showAgreementDialog$3$comsidutechexpressAgreementActivity(View view) {
        finishAffinity();
        System.exit(0);
    }

    private void openWebView(String url, String title) {
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", url);
        intent.putExtra("title", title);
        startActivity(intent);
    }

    private void saveAgreementStatus(boolean accepted) {
        getSharedPreferences(PREFS_NAME, 0).edit().putBoolean(AGREEMENT_ACCEPTED, accepted).apply();
    }

    private void proceedToSplash() {
        startActivity(new Intent(this, (Class<?>) SplashActivity.class));
        finish();
    }

    private void initializeSDKsAndProceed() {
        MyApplication.getInstance().initializeSDKsAfterAgreement();
        proceedToSplash();
    }
}
