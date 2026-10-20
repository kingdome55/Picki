package com.sidutech.express.util;

import android.content.Context;
import android.text.TextUtils;
import com.sidutech.express.ExpressWidgetProvider;
import com.sidutech.express.Login.SessionManager;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.dao.MonthlyQuotaDao;
import com.sidutech.express.serverenity.SignCountReq;
import com.sidutech.express.serverenity.SignCountRes;
import java.io.IOException;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* JADX INFO: loaded from: classes2.dex */
public class SignHelper {

    public interface SignCallback {
        void onError(String message);

        void onNotLoggedIn();

        void onQuotaInsufficient();

        void onSuccess(int signedCount);
    }

    public static int checkSignEligibility(Context context, int signCount) {
        boolean z = true;
        if (!SessionManager.isLogIn(context.getSharedPreferences("config", 0))) {
            return 1;
        }
        if (!UserInfoUtil.isValidVip(context) && !UserInfoUtil.isValidUltra(context)) {
            z = false;
        }
        return (z || UserInfoUtil.isEndDateValid(context) || MonthlyQuotaDao.getInstance(context).canSignMore(signCount)) ? 0 : 2;
    }

    public static void signExpress(final Context context, final List<Long> itemIds, final SignCallback callback) {
        new Thread(new Runnable() { // from class: com.sidutech.express.util.SignHelper$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SignHelper.lambda$signExpress$0(context, itemIds, callback);
            }
        }).start();
    }

    static /* synthetic */ void lambda$signExpress$0(Context context, List list, SignCallback signCallback) {
        try {
            int iCheckSignEligibility = checkSignEligibility(context, list.size());
            boolean z = true;
            if (iCheckSignEligibility == 1) {
                if (signCallback != null) {
                    signCallback.onNotLoggedIn();
                    return;
                }
                return;
            }
            if (iCheckSignEligibility == 2) {
                if (signCallback != null) {
                    signCallback.onQuotaInsufficient();
                    return;
                }
                return;
            }
            ExpressItemDao.getInstance(context).bulkUpdateReceivedStatus(list, true);
            if (!UserInfoUtil.isValidVip(context) && !UserInfoUtil.isValidUltra(context)) {
                z = false;
            }
            if (!z) {
                if (!UserInfoUtil.isEndDateValid(context)) {
                    MonthlyQuotaDao.getInstance(context).addSignedCount(list.size());
                }
                submitSignedCountToServer(context, list.size());
            }
            ExpressWidgetProvider.updateAllWidgets(context);
            if (signCallback != null) {
                signCallback.onSuccess(list.size());
            }
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "SignHelper.signExpress异常: " + e.getMessage());
            if (signCallback != null) {
                signCallback.onError(e.getMessage());
            }
        }
    }

    public static void signExpressFromWidget(final Context context, final long itemId) {
        new Thread(new Runnable() { // from class: com.sidutech.express.util.SignHelper$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                SignHelper.lambda$signExpressFromWidget$1(context, itemId);
            }
        }).start();
    }

    static /* synthetic */ void lambda$signExpressFromWidget$1(Context context, long j) {
        try {
            if (!SessionManager.isLogIn(context.getSharedPreferences("config", 0))) {
                OutPutUtil.writeLogToFile(context, "SignHelper: 卡片签收失败 - 未登录, itemId: " + j);
                return;
            }
            if (!(UserInfoUtil.isValidVip(context) || UserInfoUtil.isValidUltra(context))) {
                OutPutUtil.writeLogToFile(context, "SignHelper: 卡片签收失败 - 非会员或会员已过期, itemId: " + j);
                return;
            }
            ExpressItemDao.getInstance(context).updateItemReceivedStatus(j, true);
            OutPutUtil.writeLogToFile(context, "SignHelper: 卡片签收成功, itemId: " + j);
            ExpressWidgetProvider.updateAllWidgets(context);
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "SignHelper.signExpressFromWidget异常: " + e.getMessage());
        }
    }

    public static void unsignExpress(final Context context, final long itemId) {
        new Thread(new Runnable() { // from class: com.sidutech.express.util.SignHelper$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SignHelper.lambda$unsignExpress$2(context, itemId);
            }
        }).start();
    }

    static /* synthetic */ void lambda$unsignExpress$2(Context context, long j) {
        try {
            ExpressItemDao.getInstance(context).updateItemReceivedStatus(j, false);
            ExpressWidgetProvider.updateAllWidgets(context);
            OutPutUtil.writeLogToFile(context, "SignHelper: 标记未签收成功, itemId: " + j);
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "SignHelper.unsignExpress异常: " + e.getMessage());
        }
    }

    private static void submitSignedCountToServer(final Context context, final int signedCount) {
        try {
            String string = context.getSharedPreferences("config", 0).getString("openid", "");
            if (TextUtils.isEmpty(string)) {
                OutPutUtil.writeLogToFile(context, "SignHelper: 提交签收数量失败：用户ID为空");
                return;
            }
            SignCountReq signCountReq = new SignCountReq();
            signCountReq.setUserId(string);
            signCountReq.setBizId(Constant.BIZ_SIGN_COUNT);
            signCountReq.setSignedCount(Long.valueOf(signedCount));
            HttpUtils.asyncPost(URL.SIGN_COUNT, JsonUtil.toJson(signCountReq), new Callback() { // from class: com.sidutech.express.util.SignHelper.1
                @Override // okhttp3.Callback
                public void onFailure(Call call, IOException e) {
                    OutPutUtil.writeLogToFile(context, "SignHelper: 提交签收数量失败: " + e.getMessage());
                }

                @Override // okhttp3.Callback
                public void onResponse(Call call, Response response) throws IOException {
                    try {
                        SignCountRes signCountRes = (SignCountRes) JsonUtil.fromJson(response.body().string(), SignCountRes.class);
                        if (signCountRes != null && signCountRes.isSuccess()) {
                            OutPutUtil.writeLogToFile(context, "SignHelper: 提交签收数量成功: " + signedCount);
                        } else {
                            OutPutUtil.writeLogToFile(context, "SignHelper: 提交签收数量失败: " + (signCountRes != null ? signCountRes.getMsg() : "未知错误"));
                        }
                    } catch (Exception e) {
                        OutPutUtil.writeLogToFile(context, "SignHelper: 解析响应失败: " + e.getMessage());
                    }
                }
            });
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "SignHelper: 提交签收异常: " + e.getMessage());
        }
    }
}
