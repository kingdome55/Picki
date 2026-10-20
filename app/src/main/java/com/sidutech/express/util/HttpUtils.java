package com.sidutech.express.util;

import android.util.Log;
import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.ConnectionSpec;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.TlsVersion;

/* JADX INFO: loaded from: classes2.dex */
public class HttpUtils {
    private static final MediaType JSON;
    private static OkHttpClient client;
    private static final Interceptor localModeInterceptor;

    static {
        Interceptor interceptor = new Interceptor() { // from class: com.sidutech.express.util.HttpUtils.1
            @Override // okhttp3.Interceptor
            public Response intercept(Interceptor.Chain chain) throws IOException {
                if (LocalModeManager.isLocalMode()) {
                    return new Response.Builder().code(0).message("本地模式网络不可用").request(chain.request()).protocol(Protocol.HTTP_1_1).build();
                }
                return chain.proceed(chain.request());
            }
        };
        localModeInterceptor = interceptor;
        client = null;
        client = new OkHttpClient.Builder().connectionSpecs(Collections.singletonList(new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS).tlsVersions(TlsVersion.TLS_1_2).build())).connectTimeout(30L, TimeUnit.SECONDS).readTimeout(30L, TimeUnit.SECONDS).addInterceptor(interceptor).build();
        JSON = MediaType.parse("application/json; charset=utf-8");
    }

    public static void asyncPost(String url, String jsonBody, final Callback callback) {
        Log.i("asyncPost", url);
        Log.i("jsonBody", jsonBody);
        client.newCall(new Request.Builder().url(url).post(RequestBody.create(jsonBody, JSON)).header("Content-Type", "application/json").build()).enqueue(new Callback() { // from class: com.sidutech.express.util.HttpUtils.2
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                if (!LocalModeManager.isLocalMode()) {
                    callback.onFailure(call, e);
                } else {
                    callback.onFailure(call, new IOException("本地模式网络不可用，请先关闭本地模式"));
                }
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (!LocalModeManager.isLocalMode()) {
                    callback.onResponse(call, response);
                } else {
                    callback.onFailure(call, new IOException("本地模式网络不可用，请先关闭本地模式"));
                }
            }
        });
    }

    public static void asyncGet(String url, final Callback callback) {
        client.newCall(new Request.Builder().url(url).build()).enqueue(new Callback() { // from class: com.sidutech.express.util.HttpUtils.3
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                if (!LocalModeManager.isLocalMode()) {
                    callback.onFailure(call, e);
                } else {
                    callback.onFailure(call, new IOException("本地模式网络不可用，请先关闭本地模式"));
                }
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (!LocalModeManager.isLocalMode()) {
                    callback.onResponse(call, response);
                } else {
                    callback.onFailure(call, new IOException("本地模式网络不可用，请先关闭本地模式"));
                }
            }
        });
    }

    public static String syncGet(String url) throws IOException {
        if (LocalModeManager.isLocalMode()) {
            throw new IOException("本地模式网络不可用，请先关闭本地模式");
        }
        Response responseExecute = client.newCall(new Request.Builder().url(url).build()).execute();
        try {
            if (responseExecute.isSuccessful() && responseExecute.body() != null) {
                String strString = responseExecute.body().string();
                if (responseExecute != null) {
                    responseExecute.close();
                }
                return strString;
            }
            throw new IOException("Request failed: " + responseExecute.code());
        } catch (Throwable th) {
            if (responseExecute != null) {
                try {
                    responseExecute.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static String syncPost(String url, String jsonBody) throws IOException {
        if (LocalModeManager.isLocalMode()) {
            throw new IOException("本地模式网络不可用，请先关闭本地模式");
        }
        Response responseExecute = client.newCall(new Request.Builder().url(url).post(RequestBody.create(jsonBody, JSON)).header("Content-Type", "application/json").build()).execute();
        try {
            if (responseExecute.isSuccessful() && responseExecute.body() != null) {
                String strString = responseExecute.body().string();
                if (responseExecute != null) {
                    responseExecute.close();
                }
                return strString;
            }
            throw new IOException("Request failed: " + responseExecute.code());
        } catch (Throwable th) {
            if (responseExecute != null) {
                try {
                    responseExecute.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }
}
