package com.sidutech.express;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.sidutech.express.serverenity.WxLoginRes;
import com.sidutech.express.util.Constant;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.JsonUtil;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class WeChatLoginManager {
    private static final String TAG = "WeChatLoginManager";
    private static final String WX_APP_ID = Constant.appId;
    private Context context;
    private LoginCallback loginCallback;
    private String serverUrl;
    private IWXAPI wxApi;

    public interface LoginCallback {
        void onLoginFailure(String errorMessage);

        void onLoginSuccess(WxLoginRes res);
    }

    public WeChatLoginManager(Context context, String serverUrl, LoginCallback callback) {
        this.context = context;
        this.serverUrl = serverUrl;
        this.loginCallback = callback;
        String str = WX_APP_ID;
        IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(context, str, true);
        this.wxApi = iwxapiCreateWXAPI;
        iwxapiCreateWXAPI.registerApp(str);
    }

    public void handleWechatResponse(Intent intent) {
        IWXAPI iwxapi;
        if (intent == null || (iwxapi = this.wxApi) == null) {
            return;
        }
        iwxapi.handleIntent(intent, new IWXAPIEventHandler() { // from class: com.sidutech.express.WeChatLoginManager.1
            @Override // com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
            public void onReq(BaseReq baseReq) {
            }

            @Override // com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
            public void onResp(BaseResp baseResp) {
                if (baseResp instanceof SendAuth.Resp) {
                    SendAuth.Resp resp = (SendAuth.Resp) baseResp;
                    int i = resp.errCode;
                    if (i == -4) {
                        WeChatLoginManager.this.loginCallback.onLoginFailure("用户拒绝了授权");
                        return;
                    }
                    if (i == -2) {
                        WeChatLoginManager.this.loginCallback.onLoginFailure("用户取消了登录");
                    } else if (i != 0) {
                        WeChatLoginManager.this.loginCallback.onLoginFailure("登录失败");
                    } else {
                        WeChatLoginManager.this.getWechatAccessToken(resp.code);
                    }
                }
            }
        });
    }

    public void sendWechatAuthRequest() {
        SendAuth.Req req = new SendAuth.Req();
        req.scope = "snsapi_userinfo";
        req.state = "wechat_sdk_demo_test";
        new Intent().addFlags(603979776);
        this.wxApi.sendReq(req);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getWechatAccessToken(String code) {
        HashMap map = new HashMap();
        map.put("error_code", code);
        map.put("appId", WX_APP_ID);
        HttpUtils.asyncPost(this.serverUrl, JsonUtil.toJson(map), new Callback() { // from class: com.sidutech.express.WeChatLoginManager.2
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                WeChatLoginManager.this.loginCallback.onLoginFailure("网络请求失败");
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    WeChatLoginManager.this.loginCallback.onLoginFailure("服务器错误: " + response.code());
                    return;
                }
                try {
                    WxLoginRes wxLoginRes = (WxLoginRes) JsonUtil.fromJson(response.body().string(), WxLoginRes.class);
                    if (wxLoginRes.isSuccess()) {
                        WeChatLoginManager.this.loginCallback.onLoginSuccess(wxLoginRes);
                    } else {
                        WeChatLoginManager.this.loginCallback.onLoginFailure(wxLoginRes.getMsg());
                    }
                } catch (Exception e) {
                    String str = "JSON解析错误: " + e.getMessage();
                    Log.e(WeChatLoginManager.TAG, str, e);
                    WeChatLoginManager.this.writeLogToFile(str + "\nStack Trace:\n" + Log.getStackTraceString(e));
                    WeChatLoginManager.this.loginCallback.onLoginFailure("登录信息解析失败");
                }
            }
        });
    }

    void writeLogToFile(String message) {
        try {
            FileWriter fileWriter = new FileWriter(new File(this.context.getExternalFilesDir(null), "wechat_login_errors.log"), true);
            fileWriter.append((CharSequence) (new Date() + ": " + message + "\n"));
            fileWriter.close();
        } catch (IOException e) {
            Log.e(TAG, "写入日志文件失败", e);
        }
    }
}
