package com.sidutech.express;

import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.sidutech.express.serverenity.VipPriceReq;
import com.sidutech.express.serverenity.VipPriceRes;
import com.sidutech.express.util.HttpUtils;
import com.sidutech.express.util.URL;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class PriceApi {
    private static final String TAG = "PriceApi";
    private static Gson gson = new Gson();

    public interface PriceCallback {
        void onFailure(String error);

        void onSuccess(VipPriceRes response);
    }

    public static void init(Context context) {
    }

    public static void getPricePlans(VipPriceReq request, final PriceCallback callback) {
        HttpUtils.asyncPost(URL.GET_PRICE_LIST, gson.toJson(request), new Callback() { // from class: com.sidutech.express.PriceApi.1
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                Log.e(PriceApi.TAG, "网络请求失败", e);
                callback.onFailure("网络请求失败: " + e.getMessage());
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    if (!response.isSuccessful()) {
                        String str = "priceApi服务器错误: " + response.code();
                        Log.e(PriceApi.TAG, str);
                        callback.onFailure(str);
                        return;
                    }
                    VipPriceRes vipPriceRes = (VipPriceRes) PriceApi.gson.fromJson(response.body().string(), VipPriceRes.class);
                    if (vipPriceRes == null) {
                        Log.e(PriceApi.TAG, "数据解析失败");
                        callback.onFailure("数据解析失败");
                    } else {
                        callback.onSuccess(vipPriceRes);
                    }
                } catch (Exception e) {
                    String str2 = "数据处理异常: " + e.getMessage();
                    Log.e(PriceApi.TAG, str2, e);
                    callback.onFailure(str2);
                }
            }
        });
    }
}
