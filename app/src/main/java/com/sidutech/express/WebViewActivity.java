package com.sidutech.express;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes2.dex */
public class WebViewActivity extends AppCompatActivity {
    private ImageView btnBack;
    private WebView webView;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);
        this.webView = (WebView) findViewById(R.id.webView);
        this.btnBack = (ImageView) findViewById(R.id.btnBack);
        this.webView.getSettings().setJavaScriptEnabled(true);
        this.webView.setWebViewClient(new WebViewClient());
        String stringExtra = getIntent().getStringExtra("url");
        String stringExtra2 = getIntent().getStringExtra("title");
        if (stringExtra2 != null) {
            ((TextView) findViewById(R.id.tvTitle)).setText(stringExtra2);
        }
        if (stringExtra != null) {
            this.webView.loadUrl(stringExtra);
        }
        this.btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WebViewActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WebViewActivity.this.m312lambda$onCreate$0$comsidutechexpressWebViewActivity(view);
            }
        });
        if (getIntent().getBooleanExtra("show_claim_button", false)) {
            findViewById(R.id.claim_button_bar).setVisibility(0);
            findViewById(R.id.btnClaim).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.WebViewActivity$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    WebViewActivity.this.m313lambda$onCreate$1$comsidutechexpressWebViewActivity(view);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-WebViewActivity, reason: not valid java name */
    /* synthetic */ void m312lambda$onCreate$0$comsidutechexpressWebViewActivity(View view) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-WebViewActivity, reason: not valid java name */
    /* synthetic */ void m313lambda$onCreate$1$comsidutechexpressWebViewActivity(View view) {
        openXiaohongshu();
    }

    private void openXiaohongshu() {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("xhsdiscover://user/67d42105000000000e01f2fc")));
        } catch (ActivityNotFoundException e) {
            Log.e("WebViewActivity", "小红书未安装，回退网页", e);
            try {
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://www.xiaohongshu.com/user/profile/67d42105000000000e01f2fc?xsec_token=YBeoJWmgo8vVI3z6NJYw7WsPHveATMZB000b0h1HVPV7o%3D&xsec_source=app_share&xhsshare=CopyLink&shareRedId=OD1GNDU2ND42NzUyOTgwNjZIOThKN0xM&apptime=1763094313&share_id=13424eddd42c4794a06bc9ecd24f9022")));
            } catch (Exception unused) {
                Toast.makeText(this, "未检测到小红书，请先安装", 0).show();
            }
        }
    }
}
