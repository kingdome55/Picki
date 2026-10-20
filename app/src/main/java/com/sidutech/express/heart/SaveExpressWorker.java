package com.sidutech.express.heart;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.work.Data;
import androidx.work.ListenableWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.sidutech.express.ExpressWidgetProvider;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.enity.ExpressItem;
import java.util.Collections;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class SaveExpressWorker extends Worker {
    private static final String TAG = "SaveExpressWorker";

    public SaveExpressWorker(Context context, WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override // androidx.work.Worker
    public ListenableWorker.Result doWork() throws Throwable {
        Log.d(TAG, "Work started at: " + new Date());
        Data inputData = getInputData();
        String string = inputData.getString(ExpressDbHelper.COLUMN_ADDRESS);
        String string2 = inputData.getString("pickupCode");
        String string3 = inputData.getString(ExpressDbHelper.COLUMN_COMPANY);
        String string4 = inputData.getString("rawSms");
        long j = inputData.getLong("timestamp", System.currentTimeMillis());
        if (string == null || string2 == null || string3 == null) {
            Log.e(TAG, "Invalid input data");
            return ListenableWorker.Result.failure();
        }
        ExpressItem expressItem = new ExpressItem(string, string2, string3);
        expressItem.setDate(new Date(j));
        expressItem.setRawSms(string4);
        try {
            ExpressItemDao.getInstance(getApplicationContext()).bulkInsert(Collections.singletonList(expressItem));
            Log.i(TAG, "Express item saved: " + expressItem);
            Context applicationContext = getApplicationContext();
            LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(new Intent("ACTION_EXPRESS_UPDATE"));
            applicationContext.sendBroadcast(new Intent(ExpressWidgetProvider.ACTION_EXPRESS_UPDATE));
            return ListenableWorker.Result.success();
        } catch (Exception e) {
            Log.e(TAG, "Database error: " + e.getMessage());
            return ListenableWorker.Result.failure();
        }
    }
}
