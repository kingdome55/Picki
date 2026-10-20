package com.sidutech.express.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.enity.DateGroup;
import com.sidutech.express.enity.ExpressItem;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressItemDao {
    private static volatile ExpressItemDao INSTANCE;
    private SQLiteDatabase db;
    private ExpressDbHelper dbHelper;

    public ExpressItemDao(Context context) {
        ExpressDbHelper expressDbHelper = new ExpressDbHelper(context);
        this.dbHelper = expressDbHelper;
        this.db = expressDbHelper.getWritableDatabase();
    }

    public static ExpressItemDao getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ExpressItemDao.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ExpressItemDao(context);
                }
            }
        }
        return INSTANCE;
    }

    public long getLastRecordTime() {
        Cursor cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT MAX(date) FROM express_items WHERE deleted = 0", null);
        long j = cursorRawQuery.moveToFirst() ? cursorRawQuery.getLong(0) : 0L;
        cursorRawQuery.close();
        return j;
    }

    public int hasUnreceivedItems() {
        Cursor cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 0 AND deleted = 0", null);
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        return i;
    }

    public void bulkInsert(List<ExpressItem> items) throws Throwable {
        SQLiteDatabase sQLiteDatabase = null;
        try {
            try {
                SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
                try {
                    writableDatabase.beginTransaction();
                    ContentValues contentValues = new ContentValues();
                    for (ExpressItem expressItem : items) {
                        if (!exists(writableDatabase, expressItem)) {
                            contentValues.clear();
                            contentValues.put(ExpressDbHelper.COLUMN_ADDRESS, expressItem.getAddress());
                            contentValues.put(ExpressDbHelper.COLUMN_PICKUP_CODE, expressItem.getPickupCode());
                            contentValues.put(ExpressDbHelper.COLUMN_COMPANY, expressItem.getCompany());
                            contentValues.put(ExpressDbHelper.COLUMN_RAW_SMS, expressItem.getRawSms());
                            contentValues.put(ExpressDbHelper.COLUMN_DETAIL_ADDRESS, expressItem.getDetailAddress());
                            contentValues.put(ExpressDbHelper.COLUMN_RECEIVED, Integer.valueOf(expressItem.isReceived() ? 1 : 0));
                            contentValues.put(ExpressDbHelper.COLUMN_DATE, Long.valueOf(expressItem.getDate().getTime()));
                            contentValues.put(ExpressDbHelper.COLUMN_DELETED, (Integer) 0);
                            writableDatabase.insert(ExpressDbHelper.TABLE_NAME, null, contentValues);
                        }
                    }
                    writableDatabase.setTransactionSuccessful();
                    Log.d("ExpressItemDao", "批量插入成功，数量: " + items.size());
                    if (writableDatabase != null) {
                        writableDatabase.endTransaction();
                    }
                } catch (Exception e) {
                    e = e;
                    Log.e("ExpressItemDao", "批量插入失败: " + e.getMessage());
                    throw new RuntimeException("批量插入失败", e);
                } catch (Throwable th) {
                    th = th;
                    sQLiteDatabase = writableDatabase;
                    if (sQLiteDatabase != null) {
                        sQLiteDatabase.endTransaction();
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e2) {
            e = e2;
        }
    }

    private boolean exists(SQLiteDatabase db, ExpressItem item) {
        boolean z = false;
        String str = String.format("SELECT COUNT(*) FROM %s WHERE %s = ? AND %s = ? AND %s >= ? AND %s < ?", ExpressDbHelper.TABLE_NAME, ExpressDbHelper.COLUMN_PICKUP_CODE, ExpressDbHelper.COLUMN_COMPANY, ExpressDbHelper.COLUMN_DATE, ExpressDbHelper.COLUMN_DATE);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(item.getDate());
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.add(5, 1);
        Cursor cursorRawQuery = db.rawQuery(str, new String[]{item.getPickupCode(), item.getCompany(), String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        if (cursorRawQuery.moveToFirst() && cursorRawQuery.getInt(0) > 0) {
            z = true;
        }
        cursorRawQuery.close();
        return z;
    }

    public List<ExpressItem> getAll() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(ExpressDbHelper.TABLE_NAME, new String[]{"_id", ExpressDbHelper.COLUMN_ADDRESS, ExpressDbHelper.COLUMN_PICKUP_CODE, ExpressDbHelper.COLUMN_COMPANY, ExpressDbHelper.COLUMN_RECEIVED, ExpressDbHelper.COLUMN_RAW_SMS, ExpressDbHelper.COLUMN_DETAIL_ADDRESS, ExpressDbHelper.COLUMN_DATE}, "deleted = 0", null, null, null, "date DESC");
        while (cursorQuery.moveToNext()) {
            long j = cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow("_id"));
            String string = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_ADDRESS));
            String string2 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PICKUP_CODE));
            String string3 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_COMPANY));
            boolean z = true;
            if (cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RECEIVED)) != 1) {
                z = false;
            }
            long j2 = cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE));
            String string4 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DETAIL_ADDRESS));
            ExpressItem expressItem = new ExpressItem(string, string2, string3);
            expressItem.setId(j);
            expressItem.setDetailAddress(string4);
            expressItem.setRawSms(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RAW_SMS)));
            expressItem.setReceived(z);
            expressItem.setDate(new Date(j2));
            arrayList.add(expressItem);
        }
        cursorQuery.close();
        return arrayList;
    }

    public void closeDB() {
        SQLiteDatabase sQLiteDatabase = this.db;
        if (sQLiteDatabase == null || !sQLiteDatabase.isOpen()) {
            return;
        }
        this.db.close();
    }

    public static void closeSharedInstance() {
        if (INSTANCE != null) {
            INSTANCE.closeDB();
            INSTANCE = null;
        }
    }

    public void updateItemReceivedStatus(long j, boolean z) {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ExpressDbHelper.COLUMN_RECEIVED, Integer.valueOf(z ? 1 : 0));
        if (z) {
            contentValues.put(ExpressDbHelper.COLUMN_RECEIVED_DATE, Long.valueOf(System.currentTimeMillis()));
        } else {
            contentValues.put(ExpressDbHelper.COLUMN_RECEIVED_DATE, (Integer) 0);
        }
        writableDatabase.update(ExpressDbHelper.TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(j)});
    }

    public void bulkUpdateReceivedStatus(List<Long> itemIds, boolean received) {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        try {
            writableDatabase.beginTransaction();
            ContentValues contentValues = new ContentValues();
            contentValues.put(ExpressDbHelper.COLUMN_RECEIVED, Integer.valueOf(received ? 1 : 0));
            contentValues.put(ExpressDbHelper.COLUMN_RECEIVED_DATE, Long.valueOf(received ? System.currentTimeMillis() : 0L));
            Iterator<Long> it = itemIds.iterator();
            while (it.hasNext()) {
                writableDatabase.update(ExpressDbHelper.TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(it.next().longValue())});
            }
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public List<ExpressItem> getAllUnreceived() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(ExpressDbHelper.TABLE_NAME, new String[]{"_id", ExpressDbHelper.COLUMN_ADDRESS, ExpressDbHelper.COLUMN_PICKUP_CODE, ExpressDbHelper.COLUMN_COMPANY, ExpressDbHelper.COLUMN_RAW_SMS, ExpressDbHelper.COLUMN_DETAIL_ADDRESS, ExpressDbHelper.COLUMN_DATE}, "received = 0 AND deleted = 0", null, null, null, "address DESC, date DESC");
        while (cursorQuery.moveToNext()) {
            long j = cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow("_id"));
            String string = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_ADDRESS));
            String string2 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PICKUP_CODE));
            String string3 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_COMPANY));
            long j2 = cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE));
            String string4 = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DETAIL_ADDRESS));
            ExpressItem expressItem = new ExpressItem(string, string2, string3);
            expressItem.setRawSms(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RAW_SMS)));
            expressItem.setDetailAddress(string4);
            expressItem.setId(j);
            expressItem.setSelected(false);
            expressItem.setDate(new Date(j2));
            arrayList.add(expressItem);
        }
        cursorQuery.close();
        return arrayList;
    }

    public void applyCorrectionRules(List<String> addressRules, List<String> companyRules) {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        try {
            writableDatabase.beginTransaction();
            if (!addressRules.isEmpty()) {
                for (String str : addressRules) {
                    if (!str.isEmpty()) {
                        ContentValues contentValues = new ContentValues();
                        contentValues.put(ExpressDbHelper.COLUMN_ADDRESS, str);
                        writableDatabase.update(ExpressDbHelper.TABLE_NAME, contentValues, "message LIKE ?", new String[]{"%" + str + "%"});
                    }
                }
            }
            if (!companyRules.isEmpty()) {
                for (String str2 : companyRules) {
                    if (!str2.isEmpty()) {
                        ContentValues contentValues2 = new ContentValues();
                        contentValues2.put(ExpressDbHelper.COLUMN_COMPANY, str2);
                        writableDatabase.update(ExpressDbHelper.TABLE_NAME, contentValues2, "message LIKE ?", new String[]{"%" + str2 + "%"});
                    }
                }
            }
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public List<DateGroup> getReceivedGroupedByReceivedDate() {
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault());
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT * FROM express_items WHERE received = 1 AND deleted = 0 ORDER BY received_date DESC", null);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        while (cursorRawQuery.moveToNext()) {
            long j = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("_id"));
            String string = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_ADDRESS));
            String string2 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PICKUP_CODE));
            String string3 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_COMPANY));
            String string4 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RAW_SMS));
            String string5 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DETAIL_ADDRESS));
            long j2 = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE));
            long j3 = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RECEIVED_DATE));
            ExpressItem expressItem = new ExpressItem(string, string2, string3);
            expressItem.setId(j);
            expressItem.setRawSms(string4);
            expressItem.setDetailAddress(string5);
            expressItem.setDate(new Date(j2));
            expressItem.setReceivedDate(new Date(j3));
            String str = simpleDateFormat.format(expressItem.getReceivedDate());
            if (!linkedHashMap.containsKey(str)) {
                linkedHashMap.put(str, new ArrayList());
            }
            ((List) linkedHashMap.get(str)).add(expressItem);
        }
        cursorRawQuery.close();
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            arrayList.add(new DateGroup((String) entry.getKey(), (List) entry.getValue()));
        }
        return arrayList;
    }

    public void deleteItem(long itemId) {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ExpressDbHelper.COLUMN_DELETED, (Integer) 1);
        writableDatabase.update(ExpressDbHelper.TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(itemId)});
    }

    public int getCount() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM express_items", null);
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        readableDatabase.close();
        return i;
    }

    public Map<String, List<ExpressItem>> getExpressItemsGroupedByDate() {
        HashMap map = new HashMap();
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT * FROM express_items WHERE deleted = 0 ORDER BY date DESC", null);
        while (cursorRawQuery.moveToNext()) {
            long j = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("_id"));
            String string = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_ADDRESS));
            String string2 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PICKUP_CODE));
            String string3 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_COMPANY));
            String string4 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RAW_SMS));
            String string5 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DETAIL_ADDRESS));
            boolean z = cursorRawQuery.getInt(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RECEIVED)) == 1;
            long j2 = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE));
            ExpressItem expressItem = new ExpressItem(string, string2, string3);
            expressItem.setId(j);
            expressItem.setRawSms(string4);
            expressItem.setDetailAddress(string5);
            expressItem.setReceived(z);
            expressItem.setDate(new Date(j2));
            String str = simpleDateFormat.format(expressItem.getDate());
            if (!map.containsKey(str)) {
                map.put(str, new ArrayList());
            }
            ((List) map.get(str)).add(expressItem);
        }
        cursorRawQuery.close();
        return map;
    }

    public List<ExpressItem> getExpressItemsByDate(String date) {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT * FROM express_items WHERE deleted = 0 AND date(date/1000, 'unixepoch') = ? ORDER BY date DESC", new String[]{date});
        while (cursorRawQuery.moveToNext()) {
            long j = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("_id"));
            String string = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_ADDRESS));
            String string2 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PICKUP_CODE));
            String string3 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_COMPANY));
            String string4 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RAW_SMS));
            String string5 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DETAIL_ADDRESS));
            boolean z = cursorRawQuery.getInt(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RECEIVED)) == 1;
            long j2 = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE));
            ExpressItem expressItem = new ExpressItem(string, string2, string3);
            expressItem.setId(j);
            expressItem.setRawSms(string4);
            expressItem.setDetailAddress(string5);
            expressItem.setReceived(z);
            expressItem.setDate(new Date(j2));
            arrayList.add(expressItem);
        }
        cursorRawQuery.close();
        return arrayList;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Map<String, List<ExpressItem>> getExpressItemsByMonth(int year, int month) {
        HashMap map = new HashMap();
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1, 0, 0, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.set(year, month, calendar.getActualMaximum(5), 23, 59, 59);
        int i = 1;
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT * FROM express_items WHERE deleted = 0 AND date >= ? AND date <= ? ORDER BY date DESC", new String[]{String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        while (cursorRawQuery.moveToNext()) {
            long j = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("_id"));
            String string = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_ADDRESS));
            String string2 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PICKUP_CODE));
            String string3 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_COMPANY));
            String string4 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RAW_SMS));
            boolean z = cursorRawQuery.getInt(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RECEIVED)) == i ? i : 0;
            long j2 = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DATE));
            long j3 = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_RECEIVED_DATE));
            String string5 = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_DETAIL_ADDRESS));
            ExpressItem expressItem = new ExpressItem(string, string2, string3);
            expressItem.setId(j);
            expressItem.setRawSms(string4);
            expressItem.setDetailAddress(string5);
            expressItem.setReceived(z);
            expressItem.setDate(new Date(j2));
            expressItem.setReceivedDate(new Date(j3));
            String str = simpleDateFormat.format(expressItem.getDate());
            if (!map.containsKey(str)) {
                map.put(str, new ArrayList());
            }
            ((List) map.get(str)).add(expressItem);
            i = 1;
        }
        cursorRawQuery.close();
        return map;
    }

    public int getTodaySignedCount() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Calendar calendar = Calendar.getInstance();
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, 999);
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 1 AND received_date >= ? AND received_date <= ? AND deleted = 0", new String[]{String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        Log.d("ExpressItemDao", "今日已签收数量: " + i);
        return i;
    }

    public boolean canSignMoreItems(int selectedCount) {
        int todaySignedCount = getTodaySignedCount();
        boolean z = todaySignedCount + selectedCount <= 3;
        Log.d("ExpressItemDao", "今日已签收: " + todaySignedCount + ", 尝试签收: " + selectedCount + ", 是否允许: " + z);
        return z;
    }

    public boolean canSignTotalItems(int selectedCount) {
        int signedCount = getSignedCount();
        boolean z = signedCount + selectedCount <= 50;
        Log.d("ExpressItemDao", "已签收: " + signedCount + ", 尝试签收: " + selectedCount + ", 是否允许: " + z);
        return z;
    }

    public int getSignedCount() {
        Cursor cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 1 AND deleted = 0", null);
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        return i;
    }

    public int getTodayReceivedCount() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Calendar calendar = Calendar.getInstance();
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, 999);
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 1 AND received_date >= ? AND received_date <= ? AND deleted = 0", new String[]{String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        return i;
    }

    public int getWeekReceivedCount() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Calendar calendar = Calendar.getInstance();
        calendar.setFirstDayOfWeek(2);
        calendar.set(7, 2);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.set(7, 1);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, 999);
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 1 AND received_date >= ? AND received_date <= ? AND deleted = 0", new String[]{String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        return i;
    }

    public int getMonthReceivedCount() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Calendar calendar = Calendar.getInstance();
        calendar.set(5, 1);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.set(5, calendar.getActualMaximum(5));
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, 999);
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 1 AND received_date >= ? AND received_date <= ? AND deleted = 0", new String[]{String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        return i;
    }

    public int getYearReceivedCount() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Calendar calendar = Calendar.getInstance();
        calendar.set(2, 0);
        calendar.set(5, 1);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        long timeInMillis = calendar.getTimeInMillis();
        calendar.set(2, 11);
        calendar.set(5, 31);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, 999);
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM express_items WHERE received = 1 AND received_date >= ? AND received_date <= ? AND deleted = 0", new String[]{String.valueOf(timeInMillis), String.valueOf(calendar.getTimeInMillis())});
        int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        cursorRawQuery.close();
        return i;
    }

    public List<String> getAllDistinctAddresses() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = this.dbHelper.getReadableDatabase().rawQuery("SELECT DISTINCT address FROM express_items WHERE deleted = 0 ORDER BY address", null);
        while (cursorRawQuery.moveToNext()) {
            arrayList.add(cursorRawQuery.getString(0));
        }
        cursorRawQuery.close();
        return arrayList;
    }
}
