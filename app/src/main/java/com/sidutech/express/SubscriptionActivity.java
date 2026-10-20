package com.sidutech.express;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.database.ExpressDbHelper;
import com.tencent.mm.opensdk.modelpay.PayReq;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class SubscriptionActivity extends AppCompatActivity {
    private static final String APP_ID = "你的微信APP_ID";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private TextView expiryDate;
    private TextView memberStatus;
    private RadioButton monthlyRadio;
    private Button payButton;
    private RadioButton quarterlyRadio;
    private IWXAPI wxApi;
    private RadioButton yearlyRadio;
    private String selectedPlan = "monthly";
    private double selectedPrice = 30.0d;
    private final OkHttpClient httpClient = new OkHttpClient();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);
        IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(this, APP_ID);
        this.wxApi = iwxapiCreateWXAPI;
        iwxapiCreateWXAPI.registerApp(APP_ID);
        this.monthlyRadio = (RadioButton) findViewById(R.id.monthly_radio);
        this.quarterlyRadio = (RadioButton) findViewById(R.id.quarterly_radio);
        this.yearlyRadio = (RadioButton) findViewById(R.id.yearly_radio);
        this.payButton = (Button) findViewById(R.id.pay_button);
        this.memberStatus = (TextView) findViewById(R.id.member_status);
        this.expiryDate = (TextView) findViewById(R.id.expiry_date);
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.SubscriptionActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SubscriptionActivity.this.m291lambda$onCreate$0$comsidutechexpressSubscriptionActivity(view);
            }
        });
        this.monthlyRadio.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.SubscriptionActivity$$ExternalSyntheticLambda1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SubscriptionActivity.this.m292lambda$onCreate$1$comsidutechexpressSubscriptionActivity(compoundButton, z);
            }
        });
        this.quarterlyRadio.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.SubscriptionActivity$$ExternalSyntheticLambda2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SubscriptionActivity.this.m293lambda$onCreate$2$comsidutechexpressSubscriptionActivity(compoundButton, z);
            }
        });
        this.yearlyRadio.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.SubscriptionActivity$$ExternalSyntheticLambda3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SubscriptionActivity.this.m294lambda$onCreate$3$comsidutechexpressSubscriptionActivity(compoundButton, z);
            }
        });
        this.payButton.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.SubscriptionActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SubscriptionActivity.this.m295lambda$onCreate$4$comsidutechexpressSubscriptionActivity(view);
            }
        });
        loadMemberStatus();
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-SubscriptionActivity, reason: not valid java name */
    /* synthetic */ void m291lambda$onCreate$0$comsidutechexpressSubscriptionActivity(View view) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-SubscriptionActivity, reason: not valid java name */
    /* synthetic */ void m292lambda$onCreate$1$comsidutechexpressSubscriptionActivity(CompoundButton compoundButton, boolean z) {
        if (z) {
            this.selectedPlan = "monthly";
            this.selectedPrice = 9.9d;
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$com-sidutech-express-SubscriptionActivity, reason: not valid java name */
    /* synthetic */ void m293lambda$onCreate$2$comsidutechexpressSubscriptionActivity(CompoundButton compoundButton, boolean z) {
        if (z) {
            this.selectedPlan = "quarterly";
            this.selectedPrice = 25.9d;
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$3$com-sidutech-express-SubscriptionActivity, reason: not valid java name */
    /* synthetic */ void m294lambda$onCreate$3$comsidutechexpressSubscriptionActivity(CompoundButton compoundButton, boolean z) {
        if (z) {
            this.selectedPlan = "yearly";
            this.selectedPrice = 69.9d;
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$4$com-sidutech-express-SubscriptionActivity, reason: not valid java name */
    /* synthetic */ void m295lambda$onCreate$4$comsidutechexpressSubscriptionActivity(View view) {
        startPayment();
    }

    private void startPayment() {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("plan", this.selectedPlan);
            jSONObject.put("price", this.selectedPrice);
            jSONObject.put(ExpressDbHelper.COLUMN_USER_ID, "test_user_123");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        this.httpClient.newCall(new Request.Builder().url("http://your-server.com/api/create_wxpay_order").post(RequestBody.create(jSONObject.toString(), JSON)).build()).enqueue(new AnonymousClass1());
    }

    /* JADX INFO: renamed from: com.sidutech.express.SubscriptionActivity$1, reason: invalid class name */
    class AnonymousClass1 implements Callback {
        AnonymousClass1() {
        }

        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
            SubscriptionActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.SubscriptionActivity$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m296lambda$onFailure$0$comsidutechexpressSubscriptionActivity$1();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onFailure$0$com-sidutech-express-SubscriptionActivity$1, reason: not valid java name */
        /* synthetic */ void m296lambda$onFailure$0$comsidutechexpressSubscriptionActivity$1() {
            Toast.makeText(SubscriptionActivity.this, "网络错误", 0).show();
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            if (response.isSuccessful()) {
                try {
                    JSONObject jSONObject = new JSONObject(response.body().string());
                    if (jSONObject.getBoolean("success")) {
                        final JSONObject jSONObject2 = jSONObject.getJSONObject("data");
                        SubscriptionActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.SubscriptionActivity$1$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                AnonymousClass1.this.m297lambda$onResponse$1$comsidutechexpressSubscriptionActivity$1(jSONObject2);
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        /* JADX INFO: renamed from: lambda$onResponse$1$com-sidutech-express-SubscriptionActivity$1, reason: not valid java name */
        /* synthetic */ void m297lambda$onResponse$1$comsidutechexpressSubscriptionActivity$1(JSONObject jSONObject) {
            SubscriptionActivity.this.launchWxPay(jSONObject);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void launchWxPay(JSONObject payParams) {
        try {
            PayReq payReq = new PayReq();
            payReq.appId = payParams.getString("appid");
            payReq.partnerId = payParams.getString("partnerid");
            payReq.prepayId = payParams.getString("prepayid");
            payReq.packageValue = payParams.getString("package");
            payReq.nonceStr = payParams.getString("noncestr");
            payReq.timeStamp = payParams.getString("timestamp");
            payReq.sign = payParams.getString("sign");
            this.wxApi.sendReq(payReq);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void loadMemberStatus() {
        this.httpClient.newCall(new Request.Builder().url("http://your-server.com/api/member_status?user_id=test_user_123").build()).enqueue(new AnonymousClass2());
    }

    /* JADX INFO: renamed from: com.sidutech.express.SubscriptionActivity$2, reason: invalid class name */
    class AnonymousClass2 implements Callback {
        @Override // okhttp3.Callback
        public void onFailure(Call call, IOException e) {
        }

        AnonymousClass2() {
        }

        @Override // okhttp3.Callback
        public void onResponse(Call call, Response response) throws IOException {
            if (response.isSuccessful()) {
                try {
                    JSONObject jSONObject = new JSONObject(response.body().string());
                    if (jSONObject.getBoolean("success")) {
                        final JSONObject jSONObject2 = jSONObject.getJSONObject("data");
                        SubscriptionActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.SubscriptionActivity$2$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                AnonymousClass2.this.m298lambda$onResponse$0$comsidutechexpressSubscriptionActivity$2(jSONObject2);
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        /* JADX INFO: renamed from: lambda$onResponse$0$com-sidutech-express-SubscriptionActivity$2, reason: not valid java name */
        /* synthetic */ void m298lambda$onResponse$0$comsidutechexpressSubscriptionActivity$2(JSONObject jSONObject) {
            try {
                SubscriptionActivity.this.updateMemberStatus(jSONObject.getString("plan"), jSONObject.getString("expiry_date"), jSONObject.getBoolean("is_active"));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMemberStatus(String plan, String expiry, boolean isActive) {
        String str;
        if (isActive) {
            plan.hashCode();
            switch (plan) {
                case "quarterly":
                    str = "季度会员";
                    break;
                case "yearly":
                    str = "年度会员";
                    break;
                case "monthly":
                    str = "月度会员";
                    break;
                default:
                    str = "";
                    break;
            }
            this.memberStatus.setText("当前状态: ".concat(str));
            this.expiryDate.setText("到期时间: " + expiry);
            return;
        }
        this.memberStatus.setText("当前状态: 非会员");
        this.expiryDate.setText("到期时间: -");
    }
}
