package com.sidutech.express.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.enity.PunchRecord;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class PunchRecordDao {
    private static volatile PunchRecordDao INSTANCE;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private ExpressDbHelper dbHelper;

    public PunchRecordDao(Context context) {
        this.dbHelper = new ExpressDbHelper(context);
    }

    public static PunchRecordDao getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (PunchRecordDao.class) {
                if (INSTANCE == null) {
                    INSTANCE = new PunchRecordDao(context);
                }
            }
        }
        return INSTANCE;
    }

    public long insertPunchRecord(PunchRecord record) {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ExpressDbHelper.COLUMN_PUNCH_PERSON, record.getPersonName());
        contentValues.put(ExpressDbHelper.COLUMN_PUNCH_TIME, Long.valueOf(record.getPunchTime().getTime()));
        contentValues.put(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL, record.getEmergencyEmail());
        contentValues.put(ExpressDbHelper.COLUMN_PUNCH_DATE, this.dateFormat.format(record.getPunchTime()));
        long jInsert = writableDatabase.insert(ExpressDbHelper.TABLE_PUNCH_RECORDS, null, contentValues);
        writableDatabase.close();
        return jInsert;
    }

    public boolean hasPunchedOnDate(String date) {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        boolean z = false;
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT COUNT(*) FROM punch_records WHERE punch_date = ?", new String[]{date});
        if (cursorRawQuery.moveToFirst()) {
            z = cursorRawQuery.getInt(0) > 0;
        }
        cursorRawQuery.close();
        readableDatabase.close();
        return z;
    }

    public Map<String, Boolean> getMonthPunchRecords(int year, int month) {
        HashMap map = new HashMap();
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT punch_date FROM punch_records WHERE punch_date LIKE ?", new String[]{String.format(Locale.getDefault(), "%04d-%02d", Integer.valueOf(year), Integer.valueOf(month + 1)) + "%"});
        while (cursorRawQuery.moveToNext()) {
            map.put(cursorRawQuery.getString(0), true);
        }
        cursorRawQuery.close();
        readableDatabase.close();
        return map;
    }

    public List<PunchRecord> getAllPunchRecords() {
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        Cursor cursorRawQuery = readableDatabase.rawQuery("SELECT * FROM punch_records ORDER BY punch_time DESC", null);
        while (cursorRawQuery.moveToNext()) {
            PunchRecord punchRecord = new PunchRecord();
            punchRecord.setId(cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PUNCH_ID)));
            punchRecord.setPersonName(cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PUNCH_PERSON)));
            punchRecord.setEmergencyEmail(cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL)));
            punchRecord.setPunchTime(new Date(cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow(ExpressDbHelper.COLUMN_PUNCH_TIME))));
            arrayList.add(punchRecord);
        }
        cursorRawQuery.close();
        readableDatabase.close();
        return arrayList;
    }

    public int updateEmergencyInfo(String personName, String emergencyEmail) {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ExpressDbHelper.COLUMN_EMERGENCY_EMAIL, emergencyEmail);
        int iUpdate = writableDatabase.update(ExpressDbHelper.TABLE_PUNCH_RECORDS, contentValues, "punch_person = ?", new String[]{personName});
        writableDatabase.close();
        return iUpdate;
    }
}
