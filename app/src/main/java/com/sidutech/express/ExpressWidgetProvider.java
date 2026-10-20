package com.sidutech.express;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import com.sidutech.express.util.OutPutUtil;
import com.sidutech.express.util.SignHelper;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_EXPRESS_UPDATE = "com.sidutech.express.ACTION_EXPRESS_UPDATE";
    public static final String ACTION_WIDGET_CHECK = "com.sidutech.express.ACTION_WIDGET_CHECK";
    public static final String EXTRA_ITEM_ID = "com.sidutech.express.EXTRA_ITEM_ID";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        OutPutUtil.writeLogToFile(context, "WidgetProvider: onUpdate被调用, ID数量: " + appWidgetIds.length);
        for (int i : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, i);
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        OutPutUtil.writeLogToFile(context, "WidgetProvider: onReceive, action: " + action);
        if (ACTION_EXPRESS_UPDATE.equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ExpressWidgetProvider.class));
            OutPutUtil.writeLogToFile(context, "WidgetProvider: ACTION_EXPRESS_UPDATE, 组件ID数量: " + appWidgetIds.length);
            for (int i : appWidgetIds) {
                updateAppWidget(context, appWidgetManager, i);
            }
            return;
        }
        if (ACTION_WIDGET_CHECK.equals(action)) {
            long longExtra = intent.getLongExtra(EXTRA_ITEM_ID, -1L);
            if (longExtra != -1) {
                SignHelper.signExpressFromWidget(context.getApplicationContext(), longExtra);
            }
        }
    }

    public void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        int i;
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.widget_express);
        int i2 = 0;
        int i3 = context.getSharedPreferences("widget_prefs", 0).getInt("widget_style", 0);
        remoteViews.setTextViewText(R.id.widget_title, "取件婆婆");
        int[] iArr = {R.drawable.widget_style_0, R.drawable.widget_style_1, R.drawable.widget_style_3, R.drawable.widget_style_2};
        if (i3 >= 0 && i3 < 4) {
            remoteViews.setInt(R.id.widget_root, "setBackgroundResource", iArr[i3]);
        }
        CharSequence[] charSequenceArr = {"", "", "", ""};
        if (i3 > 0 && i3 < 4) {
            remoteViews.setTextViewText(R.id.widget_quote, charSequenceArr[i3]);
            remoteViews.setViewVisibility(R.id.widget_quote, 0);
        } else {
            remoteViews.setViewVisibility(R.id.widget_quote, 8);
        }
        try {
            List<ExpressItem> allUnreceived = ExpressItemDao.getInstance(context.getApplicationContext()).getAllUnreceived();
            OutPutUtil.writeLogToFile(context, "WidgetProvider: 待取件数量: " + allUnreceived.size());
            remoteViews.setTextViewText(R.id.widget_count, String.valueOf(allUnreceived.size()));
            remoteViews.removeAllViews(R.id.widget_list);
            if (allUnreceived.isEmpty()) {
                remoteViews.setViewVisibility(R.id.widget_empty, 0);
                remoteViews.setViewVisibility(R.id.widget_list, 8);
            } else {
                remoteViews.setViewVisibility(R.id.widget_empty, 8);
                remoteViews.setViewVisibility(R.id.widget_list, 0);
                int iMin = Math.min(allUnreceived.size(), 3);
                int i4 = 0;
                while (i4 < iMin) {
                    ExpressItem expressItem = allUnreceived.get(i4);
                    RemoteViews remoteViews2 = new RemoteViews(context.getPackageName(), R.layout.item_widget_express);
                    String address = expressItem.getAddress();
                    if (address == null) {
                        address = "";
                    }
                    if (address.length() > 12) {
                        address = address.substring(i2, 12) + "…";
                    }
                    remoteViews2.setTextViewText(R.id.widget_item_company, address);
                    remoteViews2.setTextViewText(R.id.widget_item_code, expressItem.getPickupCode());
                    Intent intent = new Intent(context, (Class<?>) ExpressWidgetProvider.class);
                    intent.setAction(ACTION_WIDGET_CHECK);
                    intent.putExtra(EXTRA_ITEM_ID, expressItem.getId());
                    intent.putExtra("appWidgetId", appWidgetId);
                    remoteViews2.setOnClickPendingIntent(R.id.widget_item_check, PendingIntent.getBroadcast(context, (int) expressItem.getId(), intent, 201326592));
                    remoteViews.addView(R.id.widget_list, remoteViews2);
                    i4++;
                    i2 = 0;
                }
            }
            i = 0;
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateAppWidget异常: " + e.getMessage());
            remoteViews.setTextViewText(R.id.widget_count, "0");
            i = 0;
            remoteViews.setViewVisibility(R.id.widget_empty, 0);
            remoteViews.setViewVisibility(R.id.widget_list, 8);
        }
        remoteViews.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, i, new Intent(context, (Class<?>) MainActivity.class), 201326592));
        appWidgetManager.updateAppWidget(appWidgetId, remoteViews);
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onEnabled(Context context) {
        super.onEnabled(context);
        OutPutUtil.writeLogToFile(context, "WidgetProvider: onEnabled");
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onDisabled(Context context) {
        super.onDisabled(context);
        OutPutUtil.writeLogToFile(context, "WidgetProvider: onDisabled");
    }

    public static void updateAllWidgets(Context context) {
        try {
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateAllWidgets 开始");
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ExpressWidgetProvider.class));
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateAllWidgets, ID数量: " + appWidgetIds.length);
            int i = 0;
            if (appWidgetIds.length > 0) {
                int length = appWidgetIds.length;
                while (i < length) {
                    updateWidgetDirect(context, appWidgetManager, appWidgetIds[i]);
                    i++;
                }
                return;
            }
            OutPutUtil.writeLogToFile(context, "WidgetProvider: 无已添加的卡片，尝试按包名查找...");
            int[] appWidgetIds2 = appWidgetManager.getAppWidgetIds(new ComponentName(context, "com.sidutech.express.ExpressWidgetProvider"));
            OutPutUtil.writeLogToFile(context, "WidgetProvider: 兜底查找, ID数量: " + appWidgetIds2.length);
            int length2 = appWidgetIds2.length;
            while (i < length2) {
                updateWidgetDirect(context, appWidgetManager, appWidgetIds2[i]);
                i++;
            }
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateAllWidgets异常: " + e.getMessage());
        }
    }

    public static void updateWidgetDirect(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        try {
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateWidgetDirect ID=" + appWidgetId);
            new ExpressWidgetProvider().updateAppWidget(context, appWidgetManager, appWidgetId);
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateWidgetDirect 完成 ID=" + appWidgetId);
        } catch (Exception e) {
            OutPutUtil.writeLogToFile(context, "WidgetProvider: updateWidgetDirect异常: " + e.getMessage());
        }
    }
}
