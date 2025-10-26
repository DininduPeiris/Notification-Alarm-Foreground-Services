package com.dcp.notificationalarmtest;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.media.RingtoneManager;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "alarm_settings_db";
    private static final int DATABASE_VERSION = 1;

    // Table 1
    public static final String TABLE_ALARM_SETTINGS = "alarm_settings";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_RINGTONE_NAME = "ringtone_name";
    public static final String COLUMN_RINGTONE_URI = "ringtone_uri";

    // Table 2
    public static final String TABLE_ALL_APPS_SELECTION_SETTINGS = "all_apps_selection_settings";
    public static final String COLUMN_ALL_APPS_SELECTED_OPTION = "selected_option";

    // Table 3
    public static final String TABLE_SELECTED_APPS = "selected_apps";
    public static final String COLUMN_APP_PACKAGE = "app_package";

    // Table 4
    public static final String TABLE_ALL_TIME_SELECTION_SETTING = "all_time_selected";
    public static final String COLUMN_ALL_TIME_SELECTION_OPTION = "selected_option";

    // Table 5
    public static final String TABLE_TIME_GAP = "selected_times";
    public static final String COLUMN_START_TIME = "start_time";
    public static final String COLUMN_END_TIME = "end_time";

    // Create table query
    private static final String CREATE_TABLE_ALARM_SETTINGS = "CREATE TABLE " + TABLE_ALARM_SETTINGS +
            "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_RINGTONE_NAME + " NAME, " +
            COLUMN_RINGTONE_URI + " TEXT )";

    // Create table 2 query
    private static final String CREATE_ALL_APPS_SELECTION_SETTINGS = "CREATE TABLE " + TABLE_ALL_APPS_SELECTION_SETTINGS +
            "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_ALL_APPS_SELECTED_OPTION + " INTEGER )";

    // Create table 3 query
    private static final String CREATE_TABLE_SELECTED_APPS = "CREATE TABLE " + TABLE_SELECTED_APPS +
            "(" + COLUMN_APP_PACKAGE + " TEXT PRIMARY KEY)";

    // Create table 4 query
    private static final String CREATE_ALL_TIME_SELECTION_SETTINGS = "CREATE TABLE " + TABLE_ALL_TIME_SELECTION_SETTING +
            "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_ALL_TIME_SELECTION_OPTION + " INTEGER )";

    // Create table 5 query
    private static final String CREATE_TABLE_TIME_GAP =
            "CREATE TABLE " + TABLE_TIME_GAP + "(" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_START_TIME + " INTEGER," +
                    COLUMN_END_TIME + " INTEGER" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_ALARM_SETTINGS);
        db.execSQL(CREATE_ALL_APPS_SELECTION_SETTINGS);
        db.execSQL(CREATE_TABLE_SELECTED_APPS);
        db.execSQL(CREATE_ALL_TIME_SELECTION_SETTINGS);
        db.execSQL(CREATE_TABLE_TIME_GAP);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALARM_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALL_APPS_SELECTION_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SELECTED_APPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALL_TIME_SELECTION_SETTING);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIME_GAP);

        // Create tables again
        onCreate(db);
    }

    public void insertRingtone(String selectedRingtone, String ringtoneName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(DatabaseHelper.COLUMN_RINGTONE_URI, selectedRingtone);
            values.put(DatabaseHelper.COLUMN_RINGTONE_NAME, ringtoneName);

            // Delete existing rows
            db.delete(DatabaseHelper.TABLE_ALARM_SETTINGS, null, null);

            // Insert the new row
            long newRowId = db.insert(DatabaseHelper.TABLE_ALARM_SETTINGS, null, values);

        } catch (SQLException e) {
            // Handle exceptions, for example, log the error or show a message to the user
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public String getRingtoneName() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_RINGTONE_URI, DatabaseHelper.COLUMN_RINGTONE_NAME};
        String ringtoneName = "Default Ringtone";

        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALARM_SETTINGS, projection, null, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                ringtoneName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RINGTONE_NAME));
            }

        } catch (Exception e) {
            // Handle exceptions
            e.printStackTrace();
        } finally {
            db.close();
        }
        return ringtoneName;
    }

    public String getRingtone() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_RINGTONE_URI, DatabaseHelper.COLUMN_RINGTONE_NAME};
        String ringtone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM).toString();

        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALARM_SETTINGS, projection, null, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                ringtone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RINGTONE_URI));
            }

        } catch (Exception e) {
            // Handle exceptions
            e.printStackTrace();
        } finally {
            db.close();
        }
        return ringtone;
    }

    public void setAllAppsPermission(int all_app_selected) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(DatabaseHelper.COLUMN_ALL_APPS_SELECTED_OPTION, all_app_selected);
            // Delete existing rows
            db.delete(DatabaseHelper.TABLE_ALL_APPS_SELECTION_SETTINGS, null, null);

            // Insert the new row
            long newRowId = db.insert(DatabaseHelper.TABLE_ALL_APPS_SELECTION_SETTINGS, null, values);
        } catch (SQLException e) {
            // Handle exceptions, for example, log the error or show a message to the user
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public int getAllAppsPermission() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_ALL_APPS_SELECTED_OPTION};
        int allAppsSelected = 0;
        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALL_APPS_SELECTION_SETTINGS, projection, null, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                allAppsSelected = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALL_APPS_SELECTED_OPTION));
            }

        } catch (Exception e) {
            // Handle exceptions
            e.printStackTrace();
        } finally {
            db.close();
        }

        return allAppsSelected;
    }

    public void insertSelectedApp(String packageName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_APP_PACKAGE, packageName);
        db.insert(TABLE_SELECTED_APPS, null, values);
        db.close();
    }

    public void deleteSelectedApp(String appName) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SELECTED_APPS, COLUMN_APP_PACKAGE + " = ?", new String[]{appName});
        db.close();
    }

    public boolean isSelectedApp(String appName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SELECTED_APPS, new String[]{COLUMN_APP_PACKAGE},
                COLUMN_APP_PACKAGE + " = ?", new String[]{appName}, null, null, null);
        boolean isSelected = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return isSelected;
    }

    public String[] getSelectedApps() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> selectedAppsList = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_APP_PACKAGE + " FROM " + TABLE_SELECTED_APPS, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String appName = cursor.getString(cursor.getColumnIndex(COLUMN_APP_PACKAGE));
                selectedAppsList.add(appName);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();

        return selectedAppsList.toArray(new String[0]);
    }

    public void setAllTimePermission(int all_time_selected) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(DatabaseHelper.COLUMN_ALL_TIME_SELECTION_OPTION, all_time_selected);
            // Delete existing rows
            db.delete(DatabaseHelper.TABLE_ALL_TIME_SELECTION_SETTING, null, null);

            // Insert the new row
            long newRowId = db.insert(DatabaseHelper.TABLE_ALL_TIME_SELECTION_SETTING, null, values);
        } catch (SQLException e) {
            // Handle exceptions, for example, log the error or show a message to the user
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public int getAllTimePermission() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_ALL_TIME_SELECTION_OPTION};
        int allTimeSelected = 0;
        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_ALL_TIME_SELECTION_SETTING, projection, null, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                allTimeSelected = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALL_TIME_SELECTION_OPTION));
            }

        } catch (Exception e) {
            // Handle exceptions
            e.printStackTrace();
        } finally {
            db.close();
        }

        return allTimeSelected;
    }

    public void saveSelectedTimes(int startTime, int endTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        try{
            values.put(DatabaseHelper.COLUMN_START_TIME, startTime);
            values.put(DatabaseHelper.COLUMN_END_TIME, endTime);

            // Delete existing rows
            db.delete(DatabaseHelper.TABLE_TIME_GAP, null, null);

            db.insert(DatabaseHelper.TABLE_TIME_GAP, null, values);
        }catch (Exception e){
            e.printStackTrace();
        } finally {
            db.close();
        }
    }

    public int loadSelectedStartTime() {
        SQLiteDatabase db = this.getReadableDatabase();
        int selectedStartTimeInMinutes = 0;
        String[] projection = {DatabaseHelper.COLUMN_START_TIME};
        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_TIME_GAP, projection, null, null, null, null, null);
            if (cursor.moveToFirst()) {
                selectedStartTimeInMinutes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_START_TIME));
                cursor.close();
            }
        } catch (Exception e){
            e.printStackTrace();
        } finally {
            db.close();
        }
        return selectedStartTimeInMinutes;
    }

    public int loadSelectedEndTime() {
        SQLiteDatabase db = this.getReadableDatabase();
        int selectedEndTimeInMinutes = 0;
        String[] projection = {DatabaseHelper.COLUMN_END_TIME};
        try {
            Cursor cursor = db.query(DatabaseHelper.TABLE_TIME_GAP, projection, null, null, null, null, null);
            if (cursor.moveToFirst()) {
                selectedEndTimeInMinutes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_END_TIME));
                cursor.close();
            }
        } catch (Exception e){
            e.printStackTrace();
        } finally {
            db.close();
        }
        return selectedEndTimeInMinutes;
    }
}
