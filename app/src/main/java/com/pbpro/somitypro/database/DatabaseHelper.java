package com.pbpro.somitypro.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "Somity.db";
    public static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // ইউজার টেবিল
        db.execSQL("CREATE TABLE users (id TEXT PRIMARY KEY, name TEXT, phone TEXT, role TEXT, branch_id TEXT)");

        // লোন টেবিল
        db.execSQL("CREATE TABLE loans (loan_id TEXT PRIMARY KEY, user_id TEXT, amount REAL, type TEXT, installments_paid INTEGER, total_installments INTEGER)");

        // কিস্তি টেবিল
        db.execSQL("CREATE TABLE installments (inst_id INTEGER PRIMARY KEY AUTOINCREMENT, loan_id TEXT, amount REAL, due_date TEXT, status TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
