package com.example.courseproject.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.courseproject.models.Event;
import com.example.courseproject.models.Reservation;
import com.example.courseproject.models.User;
import com.example.courseproject.utils.Constants;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
        getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Constants.TABLE_USERS + " ("
                + Constants.COL_EMAIL + " TEXT PRIMARY KEY, "
                + Constants.COL_FIRST_NAME + " TEXT, "
                + Constants.COL_LAST_NAME + " TEXT, "
                + Constants.COL_PASSWORD + " TEXT, "
                + Constants.COL_GENDER + " TEXT, "
                + Constants.COL_MAJOR + " TEXT, "
                + Constants.COL_PHONE + " TEXT, "
                + Constants.COL_IS_ADMIN + " INTEGER DEFAULT 0" + ")");

        db.execSQL("CREATE TABLE " + Constants.TABLE_EVENTS + " ("
                + Constants.COL_EVENT_ID + " INTEGER PRIMARY KEY, "
                + Constants.COL_EVENT_TITLE + " TEXT, "
                + Constants.COL_EVENT_DESC + " TEXT, "
                + Constants.COL_EVENT_CATEGORY + " TEXT, "
                + Constants.COL_EVENT_DATE + " TEXT, "
                + Constants.COL_EVENT_TIME + " TEXT, "
                + Constants.COL_EVENT_LOCATION + " TEXT, "
                + Constants.COL_EVENT_IMAGE + " TEXT" + ")");

        db.execSQL("CREATE TABLE " + Constants.TABLE_RESERVATIONS + " ("
                + Constants.COL_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Constants.COL_RES_EVENT_ID + " INTEGER, "
                + Constants.COL_RES_USER_EMAIL + " TEXT, "
                + Constants.COL_RES_QUANTITY + " INTEGER, "
                + Constants.COL_RES_TYPE + " TEXT, "
                + Constants.COL_RES_DATE + " TEXT, "
                + Constants.COL_RES_STATUS + " TEXT, "
                + Constants.COL_RES_INFO + " TEXT" + ")");

        db.execSQL("CREATE TABLE " + Constants.TABLE_FAVORITES + " ("
                + Constants.COL_FAV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Constants.COL_FAV_EVENT_ID + " INTEGER, "
                + Constants.COL_FAV_USER_EMAIL + " TEXT" + ")");

        insertDefaultAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_FAVORITES);
        onCreate(db);
    }

    private void insertDefaultAdmin(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(Constants.COL_EMAIL, "admin@admin.com");
        values.put(Constants.COL_FIRST_NAME, "Admin");
        values.put(Constants.COL_LAST_NAME, "User");
        values.put(Constants.COL_PASSWORD, "3eb3fe66b31e3b4d10fa70b5cad49c7112294af6ae4e476a1c405155d45aa121");
        values.put(Constants.COL_IS_ADMIN, 1);
        
        long result = db.insertWithOnConflict(Constants.TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        if (result != -1) {
            Log.d("DatabaseHelper", "Admin user inserted/updated successfully");
        } else {
            Log.e("DatabaseHelper", "Failed to insert admin user");
        }
    }

    public void insertDefaultAdminIfMissing() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(Constants.TABLE_USERS, null, Constants.COL_EMAIL + "=?", new String[]{"admin@admin.com"}, null, null, null);
        if (cursor.getCount() == 0) {
            insertDefaultAdmin(db);
        }
        cursor.close();
    }

    public boolean isAdmin(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(Constants.TABLE_USERS, new String[]{Constants.COL_IS_ADMIN}, Constants.COL_EMAIL + "=?", new String[]{email}, null, null, null);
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
        Cursor cursor = db.rawQuery("SELECT * FROM " + Constants.TABLE_USERS, null);
        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EMAIL)));
                user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_FIRST_NAME)));
                user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_LAST_NAME)));
                user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_GENDER)));
                user.setMajor(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_MAJOR)));
                user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_PHONE)));
                user.setAdmin(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_IS_ADMIN)) == 1);
                list.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(Constants.TABLE_USERS, Constants.COL_EMAIL + "=?", new String[]{email});
        return result > 0;
    }

    public boolean deleteEvent(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(Constants.TABLE_EVENTS, Constants.COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
        return result > 0;
    }

    public boolean insertEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (event.getId() <= 0) {
            Cursor cursor = db.rawQuery("SELECT MAX(" + Constants.COL_EVENT_ID + ") FROM " + Constants.TABLE_EVENTS, null);
            int maxId = 0;
            if (cursor.moveToFirst()) {
                maxId = cursor.getInt(0);
            }
            cursor.close();
            event.setId(maxId + 1);
        }
        values.put(Constants.COL_EVENT_ID, event.getId());
        values.put(Constants.COL_EVENT_TITLE, event.getTitle());
        values.put(Constants.COL_EVENT_DESC, event.getDescription());
        values.put(Constants.COL_EVENT_CATEGORY, event.getCategory());
        values.put(Constants.COL_EVENT_DATE, event.getDate());
        values.put(Constants.COL_EVENT_TIME, event.getTime());
        values.put(Constants.COL_EVENT_LOCATION, event.getLocation());
        values.put(Constants.COL_EVENT_IMAGE, event.getImage());
        long result = db.insert(Constants.TABLE_EVENTS, null, values);
        return result != -1;
    }

    public boolean updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COL_EVENT_TITLE, event.getTitle());
        values.put(Constants.COL_EVENT_DESC, event.getDescription());
        values.put(Constants.COL_EVENT_CATEGORY, event.getCategory());
        values.put(Constants.COL_EVENT_DATE, event.getDate());
        values.put(Constants.COL_EVENT_TIME, event.getTime());
        values.put(Constants.COL_EVENT_LOCATION, event.getLocation());
        values.put(Constants.COL_EVENT_IMAGE, event.getImage());
        int result = db.update(Constants.TABLE_EVENTS, values, Constants.COL_EVENT_ID + "=?", new String[]{String.valueOf(event.getId())});
        return result > 0;
    }

    public ArrayList<Reservation> getAllReservations() {
        ArrayList<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e." + Constants.COL_EVENT_TITLE + " FROM " + Constants.TABLE_RESERVATIONS + " r " +
                "INNER JOIN " + Constants.TABLE_EVENTS + " e ON r." + Constants.COL_RES_EVENT_ID + " = e." + Constants.COL_EVENT_ID;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Reservation res = new Reservation();
                res.setResId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_RES_ID)));
                res.setEventId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_RES_EVENT_ID)));
                res.setUserEmail(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_USER_EMAIL)));
                res.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_RES_QUANTITY)));
                res.setType(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_TYPE)));
                res.setDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_DATE)));
                res.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_STATUS)));
                res.setInfo(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_INFO)));
                res.setEventTitle(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TITLE)));
                list.add(res);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean addReservation(int eventId, String userEmail, int quantity, String type, String date, String status, String info) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COL_RES_EVENT_ID, eventId);
        values.put(Constants.COL_RES_USER_EMAIL, userEmail);
        values.put(Constants.COL_RES_QUANTITY, quantity);
        values.put(Constants.COL_RES_TYPE, type);
        values.put(Constants.COL_RES_DATE, date);
        values.put(Constants.COL_RES_STATUS, status);
        values.put(Constants.COL_RES_INFO, info);
        long result = db.insert(Constants.TABLE_RESERVATIONS, null, values);
        return result != -1;
    }

    public boolean toggleFavorite(int eventId, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + Constants.TABLE_FAVORITES + " WHERE " + Constants.COL_FAV_EVENT_ID + "=? AND " + Constants.COL_FAV_USER_EMAIL + "=?", new String[]{String.valueOf(eventId), userEmail});
        boolean isNowFavorite;
        if (cursor.getCount() > 0) {
            db.delete(Constants.TABLE_FAVORITES, Constants.COL_FAV_EVENT_ID + "=? AND " + Constants.COL_FAV_USER_EMAIL + "=?", new String[]{String.valueOf(eventId), userEmail});
            isNowFavorite = false;
        } else {
            ContentValues values = new ContentValues();
            values.put(Constants.COL_FAV_EVENT_ID, eventId);
            values.put(Constants.COL_FAV_USER_EMAIL, userEmail);
            db.insert(Constants.TABLE_FAVORITES, null, values);
            isNowFavorite = true;
        }
        cursor.close();
        return isNowFavorite;
    }

    public boolean isFavorite(int eventId, String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + Constants.TABLE_FAVORITES + " WHERE " + Constants.COL_FAV_EVENT_ID + "=? AND " + Constants.COL_FAV_USER_EMAIL + "=?", new String[]{String.valueOf(eventId), userEmail});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public ArrayList<Event> getFavoriteEvents(String userEmail) {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.* FROM " + Constants.TABLE_EVENTS + " e INNER JOIN " + Constants.TABLE_FAVORITES + " f ON e." + Constants.COL_EVENT_ID + " = f." + Constants.COL_FAV_EVENT_ID + " WHERE f." + Constants.COL_FAV_USER_EMAIL + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event();
                event.setId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_ID)));
                event.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TITLE)));
                event.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_DESC)));
                event.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_CATEGORY)));
                event.setDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_DATE)));
                event.setTime(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TIME)));
                event.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_LOCATION)));
                event.setImage(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_IMAGE)));
                list.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public ArrayList<Event> getReservedEvents(String userEmail) {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.* FROM " + Constants.TABLE_EVENTS + " e INNER JOIN " + Constants.TABLE_RESERVATIONS + " r ON e." + Constants.COL_EVENT_ID + " = r." + Constants.COL_RES_EVENT_ID + " WHERE r." + Constants.COL_RES_USER_EMAIL + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event();
                event.setId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_ID)));
                event.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TITLE)));
                event.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_DESC)));
                event.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_CATEGORY)));
                event.setDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_DATE)));
                event.setTime(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TIME)));
                event.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_LOCATION)));
                event.setImage(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_IMAGE)));
                list.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void saveEvents(List<Event> events) {
        SQLiteDatabase db = this.getWritableDatabase();
        for (Event event : events) {
            ContentValues values = new ContentValues();
            values.put(Constants.COL_EVENT_ID, event.getId());
            values.put(Constants.COL_EVENT_TITLE, event.getTitle());
            values.put(Constants.COL_EVENT_DESC, event.getDescription());
            values.put(Constants.COL_EVENT_CATEGORY, event.getCategory());
            values.put(Constants.COL_EVENT_DATE, event.getDate());
            values.put(Constants.COL_EVENT_TIME, event.getTime());
            values.put(Constants.COL_EVENT_LOCATION, event.getLocation());
            values.put(Constants.COL_EVENT_IMAGE, event.getImage());
            db.insertWithOnConflict(Constants.TABLE_EVENTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    public boolean insertUser(String email, String fName, String lName, String pass, String gender, String major, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COL_EMAIL, email);
        values.put(Constants.COL_FIRST_NAME, fName);
        values.put(Constants.COL_LAST_NAME, lName);
        values.put(Constants.COL_PASSWORD, pass);
        values.put(Constants.COL_GENDER, gender);
        values.put(Constants.COL_MAJOR, major);
        values.put(Constants.COL_PHONE, phone);
        values.put(Constants.COL_IS_ADMIN, 0);
        long result = db.insert(Constants.TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean insertAdmin(String email, String fName, String lName, String pass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COL_EMAIL, email);
        values.put(Constants.COL_FIRST_NAME, fName);
        values.put(Constants.COL_LAST_NAME, lName);
        values.put(Constants.COL_PASSWORD, pass);
        values.put(Constants.COL_IS_ADMIN, 1);
        long result = db.insert(Constants.TABLE_USERS, null, values);
        return result != -1;
    }

    public Cursor getUserData(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + Constants.TABLE_USERS + " WHERE " + Constants.COL_EMAIL + " = ?", new String[]{email});
    }

    public boolean updateUserInfo(String email, String fName, String lName, String gender, String major, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COL_FIRST_NAME, fName);
        values.put(Constants.COL_LAST_NAME, lName);
        values.put(Constants.COL_GENDER, gender);
        values.put(Constants.COL_MAJOR, major);
        values.put(Constants.COL_PHONE, phone);
        int result = db.update(Constants.TABLE_USERS, values, Constants.COL_EMAIL + " = ?", new String[]{email});
        return result > 0;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Constants.COL_PASSWORD, newPassword);
        int result = db.update(Constants.TABLE_USERS, values, Constants.COL_EMAIL + " = ?", new String[]{email});
        return result > 0;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(Constants.TABLE_USERS, null, Constants.COL_EMAIL + " = ? AND " + Constants.COL_PASSWORD + " = ?", new String[]{email, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public ArrayList<Reservation> getUserReservations(String userEmail) {
        ArrayList<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e." + Constants.COL_EVENT_TITLE + " FROM " + Constants.TABLE_RESERVATIONS + " r " +
                "INNER JOIN " + Constants.TABLE_EVENTS + " e ON r." + Constants.COL_RES_EVENT_ID + " = e." + Constants.COL_EVENT_ID + " " +
                "WHERE r." + Constants.COL_RES_USER_EMAIL + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});
        if (cursor.moveToFirst()) {
            do {
                Reservation res = new Reservation();
                res.setResId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_RES_ID)));
                res.setEventId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_RES_EVENT_ID)));
                res.setUserEmail(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_USER_EMAIL)));
                res.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_RES_QUANTITY)));
                res.setType(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_TYPE)));
                res.setDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_DATE)));
                res.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_STATUS)));
                res.setInfo(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_RES_INFO)));
                res.setEventTitle(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TITLE)));
                list.add(res);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + Constants.TABLE_EVENTS, null);
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event();
                event.setId(cursor.getInt(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_ID)));
                event.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TITLE)));
                event.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_DESC)));
                event.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_CATEGORY)));
                event.setDate(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_DATE)));
                event.setTime(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_TIME)));
                event.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_LOCATION)));
                event.setImage(cursor.getString(cursor.getColumnIndexOrThrow(Constants.COL_EVENT_IMAGE)));
                list.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}