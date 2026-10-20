package com.sidutech.express.heart;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import com.sidutech.express.ExpressWidgetProvider;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.StringUtils;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";
    private static long lastProcessTime;

    void writeLogToFile(Context context, String message) {
        try {
            FileWriter fileWriter = new FileWriter(new File(context.getExternalFilesDir(null), "vosk_debug.log"), true);
            fileWriter.append((CharSequence) (new Date() + ": " + message + "\n"));
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, final Intent intent) {
        final BroadcastReceiver.PendingResult pendingResultGoAsync = goAsync();
        new Thread(new Runnable() { // from class: com.sidutech.express.heart.SmsReceiver$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SmsReceiver.this.m359lambda$onReceive$0$comsidutechexpressheartSmsReceiver(context, intent, pendingResultGoAsync);
            }
        }, "SmsReceiver-worker").start();
    }

    /* JADX INFO: renamed from: lambda$onReceive$0$com-sidutech-express-heart-SmsReceiver, reason: not valid java name */
    /* synthetic */ void m359lambda$onReceive$0$comsidutechexpressheartSmsReceiver(Context context, Intent intent, BroadcastReceiver.PendingResult pendingResult) {
        try {
            processSms(context, intent);
        } catch (Throwable e) {
            OutPutUtil.writeLogToFile(context, "[SmsReceiver] 异常: " + e.getMessage());
        } finally {
            if (pendingResult != null) {
                pendingResult.finish();
            }
        }
    }

    private void processSms(Context context, Intent intent) throws Throwable {
        OutPutUtil.writeLogToFile(context, "[SmsReceiver] onReceive 开始, action=" + intent.getAction());
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastProcessTime < 2000) {
            OutPutUtil.writeLogToFile(context, "[SmsReceiver] 节流跳过");
            return;
        }
        lastProcessTime = jCurrentTimeMillis;
        if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            OutPutUtil.writeLogToFile(context, "[SmsReceiver] 收到短信广播");
            Bundle extras = intent.getExtras();
            if (extras == null) {
                OutPutUtil.writeLogToFile(context, "[SmsReceiver] bundle为空");
                return;
            }
            Object[] objArr = (Object[]) extras.get("pdus");
            if (objArr == null || objArr.length == 0) {
                OutPutUtil.writeLogToFile(context, "[SmsReceiver] pdus为空");
                return;
            }
            OutPutUtil.writeLogToFile(context, "[SmsReceiver] 短信数量: " + objArr.length);
            for (Object obj : objArr) {
                SmsMessage smsMessageCreateFromPdu = SmsMessage.createFromPdu((byte[]) obj, extras.getString("format"));
                String messageBody = smsMessageCreateFromPdu != null ? smsMessageCreateFromPdu.getMessageBody() : "";
                String originatingAddress = smsMessageCreateFromPdu != null ? smsMessageCreateFromPdu.getOriginatingAddress() : "";
                OutPutUtil.writeLogToFile(context, "[SmsReceiver] 短信内容: " + messageBody);
                ExpressItem sms = parseSms(context, messageBody, originatingAddress);
                if (sms == null) {
                    OutPutUtil.writeLogToFile(context, "[SmsReceiver] 非快递短信，跳过");
                } else {
                    OutPutUtil.writeLogToFile(context, "[SmsReceiver] 解析成功: " + sms.getAddress() + " 取件码=" + sms.getPickupCode());
                    sms.setRawSms(messageBody);
                    Context applicationContext = context.getApplicationContext();
                    try {
                        long jCurrentTimeMillis2 = System.currentTimeMillis();
                        ExpressItemDao.getInstance(applicationContext).bulkInsert(Collections.singletonList(sms));
                        OutPutUtil.writeLogToFile(context, "[SmsReceiver] 入库成功, 耗时=" + (System.currentTimeMillis() - jCurrentTimeMillis2) + "ms");
                        long jCurrentTimeMillis3 = System.currentTimeMillis();
                        ExpressWidgetProvider.updateAllWidgets(applicationContext);
                        OutPutUtil.writeLogToFile(context, "[SmsReceiver] 卡片更新完成, 耗时=" + (System.currentTimeMillis() - jCurrentTimeMillis3) + "ms");
                    } catch (Exception e) {
                        OutPutUtil.writeLogToFile(context, "[SmsReceiver] 处理失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                    }
                }
            }
            OutPutUtil.writeLogToFile(context, "[SmsReceiver] onReceive 结束");
        }
    }

    private ExpressItem parseSms(Context context, String message, String sender) {
        String strExtractCode;
        String strExtractCompany = ExpressUtil.extractCompany(context, message, sender);
        if (strExtractCompany == null || (strExtractCode = ExpressUtil.extractCode(message)) == null) {
            return null;
        }
        String strExtractAddress = ExpressUtil.extractAddress(context, message);
        if (StringUtils.isEmpty(strExtractAddress)) {
            strExtractAddress = "未知的地址";
        }
        ExpressItem expressItem = new ExpressItem(strExtractAddress, strExtractCode, strExtractCompany);
        expressItem.setDate(new Date(System.currentTimeMillis()));
        return expressItem;
    }
}
