package com.sidutech.express.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ExpressDbHelper extends SQLiteOpenHelper {
    public static final String COLUMN_ADDRESS = "address";
    public static final String COLUMN_COMPANY = "company";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_DELETED = "deleted";
    public static final String COLUMN_DETAIL_ADDRESS = "detail_address";
    public static final String COLUMN_EMERGENCY_EMAIL = "emergency_email";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_LAST_UPDATE_TIME = "last_update_time";
    public static final String COLUMN_PICKUP_CODE = "pickup_code";
    public static final String COLUMN_PUNCH_DATE = "punch_date";
    public static final String COLUMN_PUNCH_ID = "punch_id";
    public static final String COLUMN_PUNCH_PERSON = "punch_person";
    public static final String COLUMN_PUNCH_TIME = "punch_time";
    public static final String COLUMN_QUOTA_ID = "quota_id";
    public static final String COLUMN_RAW_SMS = "message";
    public static final String COLUMN_RECEIVED = "received";
    public static final String COLUMN_RECEIVED_DATE = "received_date";
    public static final String COLUMN_SIGNED_COUNT = "signed_count";
    public static final String COLUMN_TOTAL_QUOTA = "total_quota";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_YEAR_MONTH = "year_month";
    private static final String DATABASE_NAME = "express.db";
    private static final int DATABASE_VERSION = 5;
    public static final String TABLE_MONTHLY_QUOTA = "monthly_quota";
    public static final String TABLE_NAME = "express_items";
    public static final String TABLE_PUNCH_RECORDS = "punch_records";

    public ExpressDbHelper(Context context) {
        super(context, DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 5);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE express_items (_id INTEGER PRIMARY KEY AUTOINCREMENT, address TEXT, pickup_code TEXT, company TEXT, message TEXT, received_date INTEGER  DEFAULT 0,deleted INTEGER DEFAULT 0, detail_address TEXT, received INTEGER DEFAULT 0, date INTEGER)");
        db.execSQL("CREATE TABLE punch_records (punch_id INTEGER PRIMARY KEY AUTOINCREMENT, punch_person TEXT, punch_time INTEGER, emergency_email TEXT, punch_date TEXT)");
        db.execSQL("CREATE TABLE monthly_quota (quota_id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT NOT NULL, year_month TEXT NOT NULL, total_quota INTEGER DEFAULT 30,signed_count INTEGER DEFAULT 0, last_update_time INTEGER, UNIQUE(user_id, year_month))");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE express_items ADD COLUMN deleted INTEGER DEFAULT 0");
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS punch_records (punch_id INTEGER PRIMARY KEY AUTOINCREMENT, punch_person TEXT, punch_time INTEGER, emergency_email TEXT, punch_date TEXT)");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE express_items ADD COLUMN detail_address TEXT");
        }
        if (oldVersion < 5) {
            db.execSQL("CREATE TABLE IF NOT EXISTS monthly_quota (quota_id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT NOT NULL, year_month TEXT NOT NULL, total_quota INTEGER DEFAULT 30,signed_count INTEGER DEFAULT 0, last_update_time INTEGER, UNIQUE(user_id, year_month))");
        }
    }
}
