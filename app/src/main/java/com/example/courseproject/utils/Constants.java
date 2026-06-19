package com.example.courseproject.utils;

public class Constants {
    public static final String BASE_URL = "http://10.0.2.2:8080/api/";
    public static final String EVENTS_URL = BASE_URL + "events/all";

    public static final String DATABASE_NAME = "BZU_Events.db";
    public static final int DATABASE_VERSION = 16;

    public static final String TABLE_USERS = "users";
    public static final String COL_EMAIL = "email";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_LAST_NAME = "last_name";
    public static final String COL_PASSWORD = "password";
    public static final String COL_GENDER = "gender";
    public static final String COL_MAJOR = "major";
    public static final String COL_PHONE = "phone";
    public static final String COL_IS_ADMIN = "is_admin";

    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_TITLE = "title";
    public static final String COL_EVENT_DESC = "description";
    public static final String COL_EVENT_CATEGORY = "category";
    public static final String COL_EVENT_DATE = "date";
    public static final String COL_EVENT_TIME = "time";
    public static final String COL_EVENT_LOCATION = "location";
    public static final String COL_EVENT_IMAGE = "image";

    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String COL_RES_ID = "res_id";
    public static final String COL_RES_EVENT_ID = "event_id";
    public static final String COL_RES_USER_EMAIL = "user_email";
    public static final String COL_RES_QUANTITY = "quantity";
    public static final String COL_RES_TYPE = "type";
    public static final String COL_RES_DATE = "res_date";
    public static final String COL_RES_STATUS = "status";
    public static final String COL_RES_INFO = "additional_info";

    public static final String TABLE_FAVORITES = "favorites";
    public static final String COL_FAV_ID = "fav_id";
    public static final String COL_FAV_EVENT_ID = "event_id";
    public static final String COL_FAV_USER_EMAIL = "user_email";

    public static final String PREFS_NAME = "BZU_EVENTS_PREFS";
    public static final String KEY_USER_EMAIL = "USER_EMAIL";
    public static final String KEY_IS_LOGGED_IN = "IS_LOGGED_IN";
    public static final String KEY_REMEMBERED_EMAIL = "REMEMBERED_EMAIL";
    public static final String KEY_REMEMBERED_PASSWORD = "REMEMBERED_PASSWORD";
}
