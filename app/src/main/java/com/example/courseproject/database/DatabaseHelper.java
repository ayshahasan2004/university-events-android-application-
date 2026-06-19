package com.example.courseproject.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.courseproject.models.Event;
import com.example.courseproject.models.Reservation;
import com.example.courseproject.models.User;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BZU_Events.db";
    private static final int DATABASE_VERSION = 16;

    private static final String TABLE_USERS = "users";
    private static final String COL_EMAIL = "email";
    private static final String COL_FIRST_NAME = "first_name";
    private static final String COL_LAST_NAME = "last_name";
    private static final String COL_PASSWORD = "password";
    private static final String COL_GENDER = "gender";
    private static final String COL_MAJOR = "major";
    private static final String COL_PHONE = "phone";
    private static final String COL_IS_ADMIN = "is_admin";

    private static final String TABLE_EVENTS = "events";
    private static final String COL_EVENT_ID = "id";
    private static final String COL_EVENT_TITLE = "title";
    private static final String COL_EVENT_DESC = "description";
    private static final String COL_EVENT_CATEGORY = "category";
    private static final String COL_EVENT_DATE = "date";
    private static final String COL_EVENT_TIME = "time";
    private static final String COL_EVENT_LOCATION = "location";
    private static final String COL_EVENT_IMAGE = "image";

    private static final String TABLE_RESERVATIONS = "reservations";
    private static final String COL_RES_ID = "res_id";
    private static final String COL_RES_EVENT_ID = "event_id";
    private static final String COL_RES_USER_EMAIL = "user_email";
    private static final String COL_RES_QUANTITY = "quantity";
    private static final String COL_RES_TYPE = "type";
    private static final String COL_RES_DATE = "res_date";
    private static final String COL_RES_STATUS = "status";
    private static final String COL_RES_INFO = "additional_info";

    private static final String TABLE_FAVORITES = "favorites";
    private static final String COL_FAV_ID = "fav_id";
    private static final String COL_FAV_EVENT_ID = "event_id";
    private static final String COL_FAV_USER_EMAIL = "user_email";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        // Force database to open and trigger onCreate/onUpgrade
        getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_EMAIL + " TEXT PRIMARY KEY, "
                + COL_FIRST_NAME + " TEXT, "
                + COL_LAST_NAME + " TEXT, "
                + COL_PASSWORD + " TEXT, "
                + COL_GENDER + " TEXT, "
                + COL_MAJOR + " TEXT, "
                + COL_PHONE + " TEXT, "
                + COL_IS_ADMIN + " INTEGER DEFAULT 0" + ")");

        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_EVENT_ID + " INTEGER PRIMARY KEY, "
                + COL_EVENT_TITLE + " TEXT, "
                + COL_EVENT_DESC + " TEXT, "
                + COL_EVENT_CATEGORY + " TEXT, "
                + COL_EVENT_DATE + " TEXT, "
                + COL_EVENT_TIME + " TEXT, "
                + COL_EVENT_LOCATION + " TEXT, "
                + COL_EVENT_IMAGE + " TEXT" + ")");

        db.execSQL("CREATE TABLE " + TABLE_RESERVATIONS + " ("
                + COL_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_RES_EVENT_ID + " INTEGER, "
                + COL_RES_USER_EMAIL + " TEXT, "
                + COL_RES_QUANTITY + " INTEGER, "
                + COL_RES_TYPE + " TEXT, "
                + COL_RES_DATE + " TEXT, "
                + COL_RES_STATUS + " TEXT, "
                + COL_RES_INFO + " TEXT" + ")");

        db.execSQL("CREATE TABLE " + TABLE_FAVORITES + " ("
                + COL_FAV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FAV_EVENT_ID + " INTEGER, "
                + COL_FAV_USER_EMAIL + " TEXT" + ")");

        insertDefaultAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        onCreate(db);
    }

    private void insertDefaultAdmin(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, "admin@admin.com");
        values.put(COL_FIRST_NAME, "Admin");
        values.put(COL_LAST_NAME, "User");
        // SHA-256 for Admin123!
        // Admin123! hashed: 3eb3fe66b31e3b4d10fa70b5cad49c7112294af6ae4e476a1c405155d45aa121
        values.put(COL_PASSWORD, "3eb3fe66b31e3b4d10fa70b5cad49c7112294af6ae4e476a1c405155d45aa121");
        values.put(COL_IS_ADMIN, 1);
        
        long result = db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        if (result != -1) {
            Log.d("DatabaseHelper", "Admin user inserted/updated successfully");
        } else {
            Log.e("DatabaseHelper", "Failed to insert admin user");
        }
    }

    public void insertDefaultAdminIfMissing() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_EMAIL + "=?", new String[]{"admin@admin.com"}, null, null, null);
        if (cursor.getCount() == 0) {
            insertDefaultAdmin(db);
        }
        cursor.close();
    }

    public boolean isAdmin(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_IS_ADMIN}, COL_EMAIL + "=?", new String[]{email}, null, null, null);
        boolean admin = false;
        if (cursor.moveToFirst()) {
            admin = cursor.getInt(0) == 1;
        }
        cursor.close();
        return admin;
    }

    public ArrayList<User> getAllUsers() {
        ArrayList<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS, null);
        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)));
                user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FIRST_NAME)));
                user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow(COL_LAST_NAME)));
                user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(COL_GENDER)));
                user.setMajor(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAJOR)));
                user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)));
                user.setAdmin(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_ADMIN)) == 1);
                list.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_USERS, COL_EMAIL + "=?", new String[]{email});
        return result > 0;
    }

    public boolean deleteEvent(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
        return result > 0;
    }

    public boolean insertEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        // Generate a new ID if it's 0 or not set
        if (event.getId() <= 0) {
            Cursor cursor = db.rawQuery("SELECT MAX(" + COL_EVENT_ID + ") FROM " + TABLE_EVENTS, null);
            int maxId = 0;
            if (cursor.moveToFirst()) {
                maxId = cursor.getInt(0);
            }
            cursor.close();
            event.setId(maxId + 1);
        }
        values.put(COL_EVENT_ID, event.getId());
        values.put(COL_EVENT_TITLE, event.getTitle());
        values.put(COL_EVENT_DESC, event.getDescription());
        values.put(COL_EVENT_CATEGORY, event.getCategory());
        values.put(COL_EVENT_DATE, event.getDate());
        values.put(COL_EVENT_TIME, event.getTime());
        values.put(COL_EVENT_LOCATION, event.getLocation());
        values.put(COL_EVENT_IMAGE, event.getImage());
        long result = db.insert(TABLE_EVENTS, null, values);
        return result != -1;
    }

    public boolean updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_TITLE, event.getTitle());
        values.put(COL_EVENT_DESC, event.getDescription());
        values.put(COL_EVENT_CATEGORY, event.getCategory());
        values.put(COL_EVENT_DATE, event.getDate());
        values.put(COL_EVENT_TIME, event.getTime());
        values.put(COL_EVENT_LOCATION, event.getLocation());
        values.put(COL_EVENT_IMAGE, event.getImage());
        int result = db.update(TABLE_EVENTS, values, COL_EVENT_ID + "=?", new String[]{String.valueOf(event.getId())});
        return result > 0;
    }

    public ArrayList<Reservation> getAllReservations() {
        ArrayList<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e." + COL_EVENT_TITLE + " FROM " + TABLE_RESERVATIONS + " r " +
                "INNER JOIN " + TABLE_EVENTS + " e ON r." + COL_RES_EVENT_ID + " = e." + COL_EVENT_ID;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Reservation res = new Reservation();
                res.setResId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_ID)));
                res.setEventId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_EVENT_ID)));
                res.setUserEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_USER_EMAIL)));
                res.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_QUANTITY)));
                res.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_TYPE)));
                res.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_DATE)));
                res.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_STATUS)));
                res.setInfo(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_INFO)));
                res.setEventTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_TITLE)));
                list.add(res);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean addReservation(int eventId, String userEmail, int quantity, String type, String date, String status, String info) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_RES_EVENT_ID, eventId);
        values.put(COL_RES_USER_EMAIL, userEmail);
        values.put(COL_RES_QUANTITY, quantity);
        values.put(COL_RES_TYPE, type);
        values.put(COL_RES_DATE, date);
        values.put(COL_RES_STATUS, status);
        values.put(COL_RES_INFO, info);
        long result = db.insert(TABLE_RESERVATIONS, null, values);
        return result != -1;
    }

    public boolean toggleFavorite(int eventId, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FAVORITES + " WHERE " + COL_FAV_EVENT_ID + "=? AND " + COL_FAV_USER_EMAIL + "=?", new String[]{String.valueOf(eventId), userEmail});
        boolean isNowFavorite;
        if (cursor.getCount() > 0) {
            db.delete(TABLE_FAVORITES, COL_FAV_EVENT_ID + "=? AND " + COL_FAV_USER_EMAIL + "=?", new String[]{String.valueOf(eventId), userEmail});
            isNowFavorite = false;
        } else {
            ContentValues values = new ContentValues();
            values.put(COL_FAV_EVENT_ID, eventId);
            values.put(COL_FAV_USER_EMAIL, userEmail);
            db.insert(TABLE_FAVORITES, null, values);
            isNowFavorite = true;
        }
        cursor.close();
        return isNowFavorite;
    }

    public boolean isFavorite(int eventId, String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FAVORITES + " WHERE " + COL_FAV_EVENT_ID + "=? AND " + COL_FAV_USER_EMAIL + "=?", new String[]{String.valueOf(eventId), userEmail});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public ArrayList<Event> getFavoriteEvents(String userEmail) {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.* FROM " + TABLE_EVENTS + " e INNER JOIN " + TABLE_FAVORITES + " f ON e." + COL_EVENT_ID + " = f." + COL_FAV_EVENT_ID + " WHERE f." + COL_FAV_USER_EMAIL + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event();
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
        return list;
    }

    public ArrayList<Event> getReservedEvents(String userEmail) {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.* FROM " + TABLE_EVENTS + " e INNER JOIN " + TABLE_RESERVATIONS + " r ON e." + COL_EVENT_ID + " = r." + COL_RES_EVENT_ID + " WHERE r." + COL_RES_USER_EMAIL + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event();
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
        return list;
    }

    public void deleteAllEvents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENTS, null, null);
        // تم إزالة مسح الحجوزات والمفضلات للحفاظ على بيانات المستخدم
    }

    public void saveEvents(List<Event> events) {
        SQLiteDatabase db = this.getWritableDatabase();
        // بدلاً من مسح الجدول بالكامل، نقوم بتحديث البيانات الموجودة أو إضافة الجديد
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
            db.insertWithOnConflict(TABLE_EVENTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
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
        values.put(COL_IS_ADMIN, 0);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean insertAdmin(String email, String fName, String lName, String pass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email);
        values.put(COL_FIRST_NAME, fName);
        values.put(COL_LAST_NAME, lName);
        values.put(COL_PASSWORD, pass);
        values.put(COL_IS_ADMIN, 1);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public Cursor getUserData(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
    }

    public boolean updateUserInfo(String email, String fName, String lName, String gender, String major, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, fName);
        values.put(COL_LAST_NAME, lName);
        values.put(COL_GENDER, gender);
        values.put(COL_MAJOR, major);
        values.put(COL_PHONE, phone);
        int result = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", new String[]{email});
        return result > 0;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);
        int result = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", new String[]{email});
        return result > 0;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?", new String[]{email, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public ArrayList<Reservation> getUserReservations(String userEmail) {
        ArrayList<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e." + COL_EVENT_TITLE + " FROM " + TABLE_RESERVATIONS + " r " +
                "INNER JOIN " + TABLE_EVENTS + " e ON r." + COL_RES_EVENT_ID + " = e." + COL_EVENT_ID + " " +
                "WHERE r." + COL_RES_USER_EMAIL + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});
        if (cursor.moveToFirst()) {
            do {
                Reservation res = new Reservation();
                res.setResId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_ID)));
                res.setEventId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_EVENT_ID)));
                res.setUserEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_USER_EMAIL)));
                res.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_QUANTITY)));
                res.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_TYPE)));
                res.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_DATE)));
                res.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_STATUS)));
                res.setInfo(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_INFO)));
                res.setEventTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_TITLE)));
                list.add(res);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EVENTS, null);
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event();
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
        return list;
    }
}
