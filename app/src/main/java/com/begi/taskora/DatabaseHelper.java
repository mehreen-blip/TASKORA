package com.begi.taskora;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Taskora.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_USERS = "users";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, " +
                        "email TEXT UNIQUE, " +
                        "password TEXT)";

        db.execSQL(createUsersTable);
        String createTasksTable =
                "CREATE TABLE tasks (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_email TEXT, " +
                        "title TEXT, " +
                        "description TEXT, " +
                        "status TEXT DEFAULT 'Pending', " +
                        "is_synced INTEGER DEFAULT 0)";

        db.execSQL(createTasksTable);

    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        if (oldVersion < 2) {
            db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN is_synced INTEGER DEFAULT 0"
            );
        }
    }

    // Register a new user
    public boolean registerUser(String name, String email,
                                String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);

        long result = db.insert(TABLE_USERS, null, values);

        return result != -1;
    }

    // Check login details
    public boolean loginUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, password}
        );

        boolean result = cursor.getCount() > 0;
        cursor.close();

        return result;
    }

    // Check whether an account exists
    public boolean isEmailRegistered(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email=?",
                new String[]{email}
        );

        boolean result = cursor.getCount() > 0;
        cursor.close();

        return result;
    }

    // Update password
    public boolean updatePassword(String email, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("password", password);

        int result = db.update(
                TABLE_USERS,
                values,
                "email=?",
                new String[]{email}
        );

        return result > 0;
    }

    public String getUserName(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name FROM users WHERE email=?",
                new String[]{email}
        );

        String name = "User";

        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }

        cursor.close();
        return name;
    }



    // Add a new task
    public boolean addTask(String email, String title, String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_synced", 0);
        values.put("user_email", email);
        values.put("title", title);
        values.put("description", description);
        values.put("status", "Pending");

        long result = db.insert("tasks", null, values);

        return result != -1;
    }

    // Get all tasks for a user
    public Cursor getTasks(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM tasks WHERE user_email=? ORDER BY id DESC",
                new String[]{email}
        );
    }

    // Mark a task as completed
    public boolean completeTask(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", "Completed");

        return db.update(
                "tasks",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    // Delete a task
    public boolean deleteTask(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                "tasks",
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }
    // Get tasks waiting for cloud synchronization
    public Cursor getUnsyncedTasks() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM tasks WHERE is_synced=0",
                null
        );
    }

    // Mark task as synchronized
    public boolean markTaskSynced(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_synced", 1);

        return db.update(
                "tasks",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }
}
