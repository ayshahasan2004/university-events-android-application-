package com.example.courseproject.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.courseproject.models.Event;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BZU_Events.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_USERS = "users";
    private static final String COL_EMAIL = "email";
    private static final String COL_FIRST_NAME = "first_name";
    private static final String COL_LAST_NAME = "last_name";
    private static final String COL_PASSWORD = "password";
    private static final String COL_GENDER = "gender";
    private static final String COL_MAJOR = "major";
    private static final String COL_PHONE = "phone";

    private static final String TABLE_EVENTS = "events";
    private static final String COL_EVENT_ID = "id";
    private static final String COL_EVENT_TITLE = "title";
    private static final String COL_EVENT_DESC = "description";
    private static final String COL_EVENT_CATEGORY = "category";
    private static final String COL_EVENT_DATE = "date";
    private static final String COL_EVENT_TIME = "time";
    private static final String COL_EVENT_LOCATION = "location";
    private static final String COL_EVENT_IMAGE = "image";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_EMAIL + " TEXT PRIMARY KEY, "
                + COL_FIRST_NAME + " TEXT, "
                + COL_LAST_NAME + " TEXT, "
                + COL_PASSWORD + " TEXT, "
                + COL_GENDER + " TEXT, "
                + COL_MAJOR + " TEXT, "
                + COL_PHONE + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_EVENTS_TABLE = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_EVENT_ID + " INTEGER PRIMARY KEY, "
                + COL_EVENT_TITLE + " TEXT, "
                + COL_EVENT_DESC + " TEXT, "
                + COL_EVENT_CATEGORY + " TEXT, "
                + COL_EVENT_DATE + " TEXT, "
                + COL_EVENT_TIME + " TEXT, "
                + COL_EVENT_LOCATION + " TEXT, "
                + COL_EVENT_IMAGE + " TEXT" + ")";
        db.execSQL(CREATE_EVENTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    public void saveEvents(List<Event> events) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENTS, null, null);

        for (Event event : events) {
            ContentValues values = new ContentValues();
            values.put(COL_EVENT_ID, event.getId());
            values.put(COL_EVENT_TITLE, event.getTitle());
            values.put(COL_EVENT_DESC, event.getDescription());
            values.put(COL_EVENT_CATEGORY, event.getCategory());
            values.put(COL_EVENT_DATE, event.getDate());
            values.put(COL_EVENT_TIME, event.getTime());
            values.put(COL_EVENT_LOCATION, event.getLocation());
            values.put(COL_EVENT_IMAGE, event.getImage());
            db.insert(TABLE_EVENTS, null, values);
        }
        db.close();
    }

    public boolean insertUser(String email, String fName, String lName, String pass, String gender, String major, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email);
        values.put(COL_FIRST_NAME, fName);
        values.put(COL_LAST_NAME, lName);
        values.put(COL_PASSWORD, pass);
        values.put(COL_GENDER, gender);
        values.put(COL_MAJOR, major);
        values.put(COL_PHONE, phone);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }
    public int getEventsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM events", null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }
    public java.util.ArrayList<com.example.courseproject.models.Event> getAllEvents() {
        java.util.ArrayList<com.example.courseproject.models.Event> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EVENTS, null);

        if (cursor.moveToFirst()) {
            do {
                com.example.courseproject.models.Event event = new com.example.courseproject.models.Event();
                event.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_ID)));
                event.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_TITLE)));
                event.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_DESC)));
                event.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_CATEGORY)));
                event.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_DATE)));
                event.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_TIME)));
                event.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_LOCATION)));
                event.setImage(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_IMAGE)));
                list.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
}
