package com.example.wordsrecordproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBService extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "RecordXiYuan_Work.db";
    private static final int DATABASE_VERSION = 1;

    public DBService(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建表之前检查表是否已存在
        if (!isTableExists(db, "RecordXiYuan")) {
            // 如果表不存在，创建表
            String sql = "CREATE TABLE RecordXiYuan (\n" +
                    "    _id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    "    date TEXT,\n" +
                    "    floor_hall TEXT,\n" +
                    "    table_count INTEGER,\n" +
                    "    number_of_people INTEGER,\n" +
                    "    remark TEXT\n" +
                    ");";
            db.execSQL(sql);
        }
        // 创建厂记录表，增加 date 字段用于记录创建日期，以及 duration 字段用于记录工作时长
        if (!isTableExists(db, "RecordOther")) {
            String sqlOther = "CREATE TABLE RecordOther (" +
                    "    _id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "    date TEXT," +
                    "    duration TEXT," +
                    "    factory_name TEXT," +
                    "    remark TEXT" +
                    ");";
            db.execSQL(sqlOther);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库升级逻辑，如果版本变化，可以在这里处理
    }

    public Cursor queryAll() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM RecordXiYuan", null);
    }

    public Cursor queryRecordById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        String[] selectionArgs = {String.valueOf(id)};
        return db.rawQuery("SELECT * FROM RecordXiYuan WHERE _id = ?", selectionArgs);
    }

    public void deleteRecordById(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String selection = "_id=?";
        String[] selectionArgs = {String.valueOf(id)};
        db.delete("RecordXiYuan", selection, selectionArgs);
    }

    public void updateRecordById(int id, String date, String floorHall, int tableCount, int numberOfPeople, String remark) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("floor_hall", floorHall);
        values.put("table_count", tableCount);
        values.put("number_of_people", numberOfPeople);
        values.put("remark", remark);

        String selection = "_id=?";
        String[] selectionArgs = {String.valueOf(id)};

        db.update("RecordXiYuan", values, selection, selectionArgs);
    }

    public void addRecord(String date, String floorHall, int tableCount, int numberOfPeople, String remark) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("floor_hall", floorHall);
        values.put("table_count", tableCount);
        values.put("number_of_people", numberOfPeople);
        values.put("remark", remark);

        db.insert("RecordXiYuan", null, values);
    }

    public void addOtherRecord(String date, String duration, String factoryName, String remark) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("duration", duration);
        values.put("factory_name", factoryName);
        values.put("remark", remark);
        db.insert("RecordOther", null, values);
    }

    public void updateOtherRecordById(int id, String date, String duration, String factoryName, String remark) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("duration", duration);
        values.put("factory_name", factoryName);
        values.put("remark", remark);
        String selection = "_id=?";
        String[] selectionArgs = {String.valueOf(id)};
        db.update("RecordOther", values, selection, selectionArgs);
    }

    public void deleteOtherRecordById(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String selection = "_id=?";
        String[] selectionArgs = { String.valueOf(id) };
        db.delete("RecordOther", selection, selectionArgs);
    }

    public Cursor queryOtherById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        String[] selectionArgs = { String.valueOf(id) };
        return db.rawQuery("SELECT * FROM RecordOther WHERE _id = ?", selectionArgs);
    }

    private boolean isTableExists(SQLiteDatabase db, String tableName) {
        if (db == null || !db.isOpen()) {
            return false;
        }

        Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{tableName});
        try {
            return cursor.getCount() > 0;
        } finally {
            cursor.close();
        }
    }

    public Cursor queryCombinedByType(String recordType) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "";
        if ("酒店".equals(recordType)) {
            sql = "SELECT _id, date, floor_hall AS field1, table_count AS field2, number_of_people AS field3, remark, '酒店' AS record_type " +
                    "FROM RecordXiYuan ORDER BY date DESC";
        } else if ("厂".equals(recordType)) {
            sql = "SELECT _id, date, factory_name AS field1, duration AS field2, NULL AS field3, remark, '厂' AS record_type " +
                    "FROM RecordOther ORDER BY date DESC";
        }
        return db.rawQuery(sql, null);
    }

}
