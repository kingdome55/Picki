package com.sidutech.express;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.adapter.PriceListAdapter;
import com.sidutech.express.enmus.PriceCode;
import com.sidutech.express.serverenity.OrderInfoReq;
import com.sidutech.express.serverenity.OrderInfoRes;
import com.sidutech.express.serverenity.VipPriceReq;
import com.sidutech.express.serverenity.VipPriceRes;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.sidutech.express.util.URL;
import com.sidutech.express.util.UserInfoUtil;
import com.tencent.mm.opensdk.modelpay.PayReq;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class VipActivity extends AppCompatActivity implements PriceApi.PriceCallback {
    private PriceListAdapter adapter;
    private ImageView btnBack;
    private Button btnPurchase;
    private CheckBox cbAgreement;
    private ListView listView;
    private TextView tvLoadingBenefits;
    private WebView webViewBenefits;
    private IWXAPI wxApi;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vip);
        IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(this, Constant.appId);
        this.wxApi = iwxapiCreateWXAPI;
        iwxapiCreateWXAPI.registerApp(Constant.appId);
        this.btnBack = (ImageView) findViewById(R.id.btnBack);
        this.btnPurchase = (Button) findViewById(R.id.btnPurchase);
        this.webViewBenefits = (WebView) findViewById(R.id.webViewBenefits);
        this.tvLoadingBenefits = (TextView) findViewById(R.id.tvLoadingBenefits);
        PriceApi.init(getApplicationContext());
        this.listView = (ListView) findViewById(R.id.price_view);
        PriceListAdapter priceListAdapter = new PriceListAdapter(this, null);
        this.adapter = priceListAdapter;
        this.listView.setAdapter((ListAdapter) priceListAdapter);
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda2
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                VipActivity.this.m302lambda$onCreate$0$comsidutechexpressVipActivity(adapterView, view, i, j);
            }
        });
        this.adapter.setSelectedPosition(0);
        this.btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.VipActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                VipActivity.this.finish();
            }
        });
        this.cbAgreement = (CheckBox) findViewById(R.id.cbAgreement);
        ((TextView) findViewById(R.id.tvAgreement)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VipActivity.this.m303lambda$onCreate$1$comsidutechexpressVipActivity(view);
            }
        });
        this.btnPurchase.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VipActivity.this.m304lambda$onCreate$2$comsidutechexpressVipActivity(view);
            }
        });
        loadPriceData();
        setupWebView();
        loadMemberBenefitsWebPage();
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m302lambda$onCreate$0$comsidutechexpressVipActivity(AdapterView adapterView, View view, int i, long j) {
        this.adapter.setSelectedPosition(i);
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m303lambda$onCreate$1$comsidutechexpressVipActivity(View view) {
        openWebView(Constant.memberAgreement, "会员服务协议");
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m304lambda$onCreate$2$comsidutechexpressVipActivity(View view) {
        int selectedPosition = this.adapter.getSelectedPosition();
        if (selectedPosition != -1) {
            if (this.cbAgreement.isChecked()) {
                getPaymentParamsFromServer(selectedPosition);
                return;
            } else {
                showAgreementDialog(selectedPosition);
                return;
            }
        }
        Toast.makeText(this, "请选择VIP套餐", 0).show();
    }

    private void showAgreementDialog(final int selectedPosition) {
        new AlertDialog.Builder(this).setTitle("会员服务协议").setMessage("请先阅读并同意《会员服务协议》").setPositiveButton("同意", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                VipActivity.this.m307lambda$showAgreementDialog$3$comsidutechexpressVipActivity(selectedPosition, dialogInterface, i);
            }
        }).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                VipActivity.this.m308lambda$showAgreementDialog$4$comsidutechexpressVipActivity(dialogInterface, i);
            }
        }).setCancelable(false).create().show();
    }

    /* JADX INFO: renamed from: lambda$showAgreementDialog$3$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m307lambda$showAgreementDialog$3$comsidutechexpressVipActivity(int i, DialogInterface dialogInterface, int i2) {
        this.cbAgreement.setChecked(true);
        getPaymentParamsFromServer(i);
    }

    /* JADX INFO: renamed from: lambda$showAgreementDialog$4$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m308lambda$showAgreementDialog$4$comsidutechexpressVipActivity(DialogInterface dialogInterface, int i) {
        Toast.makeText(this, "需要同意协议才能购买", 0).show();
    }

    private void getPaymentParamsFromServer(int selectedPosition) {
        String billingCycle = this.adapter.getItem(selectedPosition).getBillingCycle();
        OrderInfoReq orderInfoReq = new OrderInfoReq();
        orderInfoReq.setAppId(Constant.appId);
        orderInfoReq.setBizCode(PriceCode.express.getCode());
        orderInfoReq.setOpenId(UserInfoUtil.getUserOpenId(this));
        orderInfoReq.setBillingCycle(billingCycle);
        HttpUtils.asyncPost(URL.CREATE_ORDER, JsonUtil.toJson(orderInfoReq), new AnonymousClass2());
    }

    /* JADX INFO: renamed from: com.sidutech.express.VipActivity$2, reason: invalid class name */
    class AnonymousClass2 implements Callback {
        AnonymousClass2() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, final IOException e) {
            VipActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.VipActivity$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m309lambda$onFailure$0$comsidutechexpressVipActivity$2(e);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-VipActivity$2, reason: not valid java name */
        /* synthetic */ void m309lambda$onFailure$0$comsidutechexpressVipActivity$2(IOException iOException) {
            Toast.makeText(VipActivity.this, "下单失败: " + iOException.getMessage(), 0).show();
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, final Response response) throws IOException {
            if (response.isSuccessful() && response.body() != null) {
                try {
                    OrderInfoRes orderInfoRes = (OrderInfoRes) JsonUtil.fromJson(response.body().string(), OrderInfoRes.class);
                    VipActivity.this.onPaymentParamsReceived(Constant.appId, orderInfoRes.getPartnerId(), orderInfoRes.getPrepayId(), "Sign=WXPay", orderInfoRes.getTimestamp(), orderInfoRes.getNoncestr(), orderInfoRes.getSign());
                    return;
                } catch (Exception unused) {
                    VipActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.VipActivity$2$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            AnonymousClass2.this.m310lambda$onResponse$1$comsidutechexpressVipActivity$2();
                        }
                    });
                    return;
                }
            }
            VipActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.VipActivity$2$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass2.this.m311lambda$onResponse$2$comsidutechexpressVipActivity$2(response);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-VipActivity$2, reason: not valid java name */
        /* synthetic */ void m310lambda$onResponse$1$comsidutechexpressVipActivity$2() {
            Toast.makeText(VipActivity.this, "解析订单响应失败", 0).show();
        }

        /* JADX INFO: renamed from: lambda$onResponse$2$com-sidutech-express-VipActivity$2, reason: not valid java name */
        /* synthetic */ void m311lambda$onResponse$2$comsidutechexpressVipActivity$2(Response response) {
            Toast.makeText(VipActivity.this, "下单失败: " + response.code(), 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPaymentParamsReceived(String appId, String partnerId, String prepayId, String packageValue, String timeStamp, String nonceStr, String sign) {
        if (!this.wxApi.isWXAppInstalled()) {
            Toast.makeText(this, "未安装微信客户端", 0).show();
            return;
        }
        PayReq payReq = new PayReq();
        payReq.appId = appId;
        payReq.partnerId = partnerId;
        payReq.prepayId = prepayId;
        payReq.packageValue = packageValue;
        payReq.timeStamp = timeStamp;
        payReq.nonceStr = nonceStr;
        payReq.sign = sign;
        this.wxApi.sendReq(payReq);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void navigateToSettings() {
        Intent intent = new Intent(this, (Class<?>) MeActivity.class);
        intent.addFlags(603979776);
        startActivity(intent);
        finish();
    }

    private void loadPriceData() {
        SharedPreferences sharedPreferences = getSharedPreferences("config", 0);
        VipPriceReq vipPriceReq = new VipPriceReq();
        vipPriceReq.setOpenId(sharedPreferences.getString("openid", ""));
        vipPriceReq.setAppId(Constant.appId);
        vipPriceReq.setBizCode(PriceCode.express.getCode());
        PriceApi.getPricePlans(vipPriceReq, this);
    }

    @Override // com.sidutech.express.PriceApi.PriceCallback
    public void onSuccess(final VipPriceRes response) {
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                VipActivity.this.m306lambda$onSuccess$5$comsidutechexpressVipActivity(response);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onSuccess$5$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m306lambda$onSuccess$5$comsidutechexpressVipActivity(VipPriceRes vipPriceRes) {
        if (vipPriceRes.isSuccess()) {
            Log.i("会员列表返回报文", JsonUtil.toJson(vipPriceRes.getList()));
            this.adapter.updateData(vipPriceRes.getList());
        } else {
            Toast.makeText(this, "业务处理失败: " + vipPriceRes.getBizCode(), 0).show();
        }
    }

    @Override // com.sidutech.express.PriceApi.PriceCallback
    public void onFailure(final String error) {
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                VipActivity.this.m305lambda$onFailure$6$comsidutechexpressVipActivity(error);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onFailure$6$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m305lambda$onFailure$6$comsidutechexpressVipActivity(String str) {
        Toast.makeText(this, str, 0).show();
    }

    private void adjustWebViewForMobile() {
        this.webViewBenefits.loadUrl("javascript:(function() { var style = document.createElement('style'); style.type = 'text/css'; style.innerHTML = 'body { background-color: #FFFFFF !important; } .container { max-width: 100% !important; padding: 10px !important; }'; document.head.appendChild(style); })()");
    }

    private void loadMemberBenefitsWebPage() {
        if (Constant.memberLevel != null && !Constant.memberLevel.isEmpty()) {
            this.webViewBenefits.loadUrl(Constant.memberLevel);
        } else {
            this.tvLoadingBenefits.setText("请返回上一个页面查看会员权益");
        }
    }

    private void openWebView(String url, String title) {
        Intent intent = new Intent(this, (Class<?>) WebViewActivity.class);
        intent.putExtra("url", url);
        intent.putExtra("title", title);
        startActivity(intent);
    }

    private void setupWebView() {
        WebSettings settings = this.webViewBenefits.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setCacheMode(-1);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NARROW_COLUMNS);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setTextZoom(100);
        this.webViewBenefits.setVerticalScrollBarEnabled(false);
        this.webViewBenefits.setHorizontalScrollBarEnabled(false);
        this.webViewBenefits.setWebViewClient(new WebViewClient() { // from class: com.sidutech.express.VipActivity.3
            @Override // android.webkit.WebViewClient
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                VipActivity.this.tvLoadingBenefits.setVisibility(0);
                VipActivity.this.tvLoadingBenefits.setText("正在加载会员权益...");
            }

            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                VipActivity.this.tvLoadingBenefits.setVisibility(8);
                VipActivity.this.adjustWebViewForCompleteDisplay();
            }

            @Override // android.webkit.WebViewClient
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                VipActivity.this.tvLoadingBenefits.setText("加载失败，请检查网络连接");
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }
        });
        this.webViewBenefits.setWebChromeClient(new WebChromeClient() { // from class: com.sidutech.express.VipActivity.4
            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                if (newProgress < 100) {
                    VipActivity.this.tvLoadingBenefits.setText("加载中... " + newProgress + "%");
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void adjustWebViewForCompleteDisplay() {
        this.webViewBenefits.postDelayed(new Runnable() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                VipActivity.this.m299lambda$adjustWebViewForCompleteDisplay$7$comsidutechexpressVipActivity();
            }
        }, 1500L);
    }

    /* JADX INFO: renamed from: lambda$adjustWebViewForCompleteDisplay$7$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m299lambda$adjustWebViewForCompleteDisplay$7$comsidutechexpressVipActivity() {
        this.webViewBenefits.loadUrl("javascript:(function() { var style = document.createElement('style'); style.type = 'text/css'; style.innerHTML = 'body { margin: 0 !important; padding: 24px !important; background-color: #FFFFFF !important; max-width: 100% !important; overflow-x: hidden !important; font-family: sans-serif !important; line-height: 1.5 !important; } img { max-width: 100% !important; height: auto !important; display: block !important; margin: 10px auto !important; } table { width: 100% !important; border-collapse: collapse !important; margin: 10px 0 !important; table-layout: fixed !important; word-wrap: break-word !important; } td, th { padding: 8px 12px !important; border: 1px solid #ddd !important; text-align: center !important; word-break: keep-all !important; white-space: nowrap !important; overflow: hidden !important; text-overflow: ellipsis !important; } table th:nth-child(1), table td:nth-child(1) { width: 25% !important; } table th:nth-child(2), table td:nth-child(2) { width: 25% !important; } table th:nth-child(3), table td:nth-child(3) { width: 25% !important; } table th:nth-child(4), table td:nth-child(4) { width: 25% !important; min-width: 80px !important; } .container, .content { max-width: 100% !important; padding: 0 !important; } h1, h2, h3, h4, h5, h6 { color: #333333 !important; margin-top: 20px !important; margin-bottom: 12px !important; } h1 { font-size: 22px !important; font-weight: bold !important; } h2 { font-size: 18px !important; font-weight: bold !important; } p { margin: 12px 0 !important; } ul, ol { margin: 12px 0 !important; padding-left: 24px !important; }'; document.head.appendChild(style); })()");
        adjustWebViewHeight();
    }

    private void adjustWebViewHeight() {
        this.webViewBenefits.postDelayed(new Runnable() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                VipActivity.this.m301lambda$adjustWebViewHeight$9$comsidutechexpressVipActivity();
            }
        }, 800L);
    }

    /* JADX INFO: renamed from: lambda$adjustWebViewHeight$9$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m301lambda$adjustWebViewHeight$9$comsidutechexpressVipActivity() {
        this.webViewBenefits.evaluateJavascript("(function() { var body = document.body, html = document.documentElement; var height = Math.max(body.scrollHeight, body.offsetHeight, html.clientHeight, html.scrollHeight, html.offsetHeight); return height; })();", new ValueCallback() { // from class: com.sidutech.express.VipActivity$$ExternalSyntheticLambda5
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                VipActivity.this.m300lambda$adjustWebViewHeight$8$comsidutechexpressVipActivity((String) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$adjustWebViewHeight$8$com-sidutech-express-VipActivity, reason: not valid java name */
    /* synthetic */ void m300lambda$adjustWebViewHeight$8$comsidutechexpressVipActivity(String str) {
        try {
            String strReplaceAll = str.replaceAll("\"", "");
            if (strReplaceAll.equals("null") || strReplaceAll.isEmpty()) {
                return;
            }
            int i = (int) Float.parseFloat(strReplaceAll);
            float f = getResources().getDisplayMetrics().density;
            int i2 = (int) (i / f);
            int iMax = Math.max(800, Math.min(i2, 2500));
            ViewGroup.LayoutParams layoutParams = this.webViewBenefits.getLayoutParams();
            layoutParams.height = (int) (iMax * f);
            this.webViewBenefits.setLayoutParams(layoutParams);
            Log.d("WebViewHeight", "内容高度: " + i2 + "dp, 设置高度: " + iMax + "dp");
            this.webViewBenefits.scrollTo(0, 0);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("WebViewHeight", "调整高度失败: " + e.getMessage());
        }
    }
}
