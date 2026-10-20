package com.sidutech.express;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.sidutech.express.util.OutPutUtil;

/* JADX INFO: loaded from: classes2.dex */
public class WidgetAddedReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        OutPutUtil.writeLogToFile(context, "WidgetDebug: ===== WidgetAddedReceiver.onReceive() =====");
        OutPutUtil.writeLogToFile(context, "WidgetDebug: intent=" + (intent != null ? intent.toString() : "null"));
        if (intent != null) {
            OutPutUtil.writeLogToFile(context, "WidgetDebug: intent.action=" + intent.getAction());
            OutPutUtil.writeLogToFile(context, "WidgetDebug: intent.extras=" + (intent.getExtras() != null ? intent.getExtras().keySet().toString() : "null"));
        }
        int intExtra = intent.getIntExtra("appWidgetId", 0);
        OutPutUtil.writeLogToFile(context, "WidgetDebug: 回调appWidgetId=" + intExtra + ", INVALID=0");
        int[] appWidgetIds = AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, (Class<?>) ExpressWidgetProvider.class));
        OutPutUtil.writeLogToFile(context, "WidgetDebug: 当前小部件数量=" + appWidgetIds.length);
        for (int i = 0; i < appWidgetIds.length; i++) {
            OutPutUtil.writeLogToFile(context, "WidgetDebug: 已有小部件#" + i + " ID=" + appWidgetIds[i]);
        }
        boolean z = true;
        boolean z2 = intExtra != 0 && intExtra > 0;
        boolean z3 = appWidgetIds.length > 0;
        OutPutUtil.writeLogToFile(context, "WidgetDebug: 判断条件 - callbackValid=" + z2 + ", existingWidgets=" + z3);
        if (!z2 && !z3) {
            z = false;
        }
        if (z) {
            OutPutUtil.writeLogToFile(context, "WidgetDebug: ★ 添加成功!".concat(z2 ? " (回调ID有效)" : " (已有小部件)"));
            try {
                ExpressWidgetProvider.updateAllWidgets(context.getApplicationContext());
                OutPutUtil.writeLogToFile(context, "WidgetDebug: 已触发卡片更新");
                return;
            } catch (Exception e) {
                OutPutUtil.writeLogToFile(context, "WidgetDebug: 更新卡片异常: " + e.getMessage());
                return;
            }
        }
        OutPutUtil.writeLogToFile(context, "WidgetDebug: ★ 添加失败! 回调无效且无已有小部件");
        Toast.makeText(context, "小部件添加失败", 0).show();
    }
}
