package com.sidutech.express.wxapi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import com.sidutech.express.MeActivity;
import com.sidutech.express.util.Constant;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

/* JADX INFO: loaded from: classes2.dex */
public class WXPayEntryActivity extends Activity implements IWXAPIEventHandler {
    private static final String TAG = "WXPayEntryActivity";
    private IWXAPI api;

    @Override // com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
    public void onReq(BaseReq req) {
    }

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(this, Constant.appId);
        this.api = iwxapiCreateWXAPI;
        iwxapiCreateWXAPI.handleIntent(getIntent(), this);
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        this.api.handleIntent(intent, this);
    }

    @Override // com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
    public void onResp(BaseResp resp) {
        if (resp.getType() == 5) {
            int i = resp.errCode;
            if (i == -4) {
                Toast.makeText(this, "支付被拒绝", 0).show();
            } else if (i == -2) {
                Toast.makeText(this, "支付取消", 0).show();
            } else if (i == 0) {
                updateVipStatusAndNavigate();
            } else {
                Toast.makeText(this, "支付失败: " + resp.errStr, 0).show();
            }
            finish();
        }
    }

    private void updateVipStatusAndNavigate() {
        Toast.makeText(this, "支付成功", 0).show();
        Intent intent = new Intent(this, (Class<?>) MeActivity.class);
        intent.addFlags(603979776);
        intent.putExtra("REFRESH_VIP_DATA", true);
        startActivity(intent);
    }
}
