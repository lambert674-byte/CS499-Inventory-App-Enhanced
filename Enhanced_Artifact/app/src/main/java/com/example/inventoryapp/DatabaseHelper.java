package com.example.inventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Handles the SQLite database used by the Inventory App.
 * The database stores user login information and inventory items.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "inventory_app.db";
    private static final int DATABASE_VERSION = 2;

    // User table
    private static final String TABLE_USERS = "users";
    private static final String USER_ID = "id";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";

    // Inventory table
    public static final String TABLE_INVENTORY = "inventory";
    public static final String ITEM_ID = "id";
    public static final String ITEM_NAME = "item_name";
    public static final String ITEM_QUANTITY = "quantity";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create the table that stores application users.
        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USERNAME + " TEXT UNIQUE NOT NULL, " +
                        PASSWORD + " TEXT NOT NULL)";

        // Create the table that stores inventory items.
        String createInventoryTable =
                "CREATE TABLE " + TABLE_INVENTORY + " (" +
                        ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        ITEM_NAME + " TEXT NOT NULL, " +
                        ITEM_QUANTITY + " INTEGER NOT NULL)";

        db.execSQL(createUsersTable);
        db.execSQL(createInventoryTable);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Preserve existing user and inventory records.
        // Apply only the schema changes required for each
        // new database version.

        if (oldVersion < 2 && newVersion >= 2) {
            // Version 2 uses the existing database schema.
            // Password migration is handled during login,
            // so no tables need to be deleted or recreated.
        }
    }


    // ----------------------------------------------------
    // USER DATABASE METHODS
    // ----------------------------------------------------

    /**
     * Adds a new user account to the database.
     */
    public boolean addUser(String username, String password) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(USERNAME, username);
        values.put(PASSWORD, PasswordUtils.hashPassword(password));

        long result = db.insert(TABLE_USERS, null, values);

        return result != -1;
    }

    /**
     * Checks whether a username and password match
     * an account stored in the database.
     */

    public boolean checkUser(String username, String password) {

        SQLiteDatabase db = getWritableDatabase();


        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID, PASSWORD},
                USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        )) {

            if (!cursor.moveToFirst()) {
                return false;
            }

            int userId = cursor.getInt(
                    cursor.getColumnIndexOrThrow(USER_ID)
            );

            String storedPassword = cursor.getString(
                    cursor.getColumnIndexOrThrow(PASSWORD)
            );

            // Verify passwords stored using PBKDF2.
            if (storedPassword.startsWith("pbkdf2_sha256$")) {
                return PasswordUtils.verifyPassword(
                        password, storedPassword
                );
            }

            // Legacy accounts used plaintext passwords.
            // Upgrade them after successful authentication.
            if (!storedPassword.equals(password)) {
                return false;
            }

            String upgradedHash =
                    PasswordUtils.hashPassword(password);

            ContentValues values = new ContentValues();
            values.put(PASSWORD, upgradedHash);

            int rowsUpdated = db.update(
                    TABLE_USERS,
                    values,
                    USER_ID + " = ? AND " + PASSWORD + " = ?",
                    new String[]{
                            String.valueOf(userId),
                            storedPassword
                    }
            );

            return rowsUpdated == 1;
        }
    }


    /**
     * Checks whether a username is already registered.
     */
    public boolean usernameExists(String username) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID},
                USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        boolean exists = cursor.getCount() > 0;

        cursor.close();

        return exists;
    }

    // ----------------------------------------------------
    // INVENTORY DATABASE METHODS
    // ----------------------------------------------------

    /**
     * CREATE:
     * Adds a new inventory item to the database.
     */
    public boolean addInventoryItem(String itemName, int quantity) {
        if (itemName == null || itemName.trim().isEmpty()
                || quantity < 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ITEM_NAME, itemName);
        values.put(ITEM_QUANTITY, quantity);

        long result = db.insert(
                TABLE_INVENTORY,
                null,
                values
        );

        return result != -1;
    }

    /**
     * READ:
     * Returns all inventory items stored in the database.
     */
    public Cursor getAllInventoryItems() {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_INVENTORY,
                new String[]{
                        ITEM_ID,
                        ITEM_NAME,
                        ITEM_QUANTITY
                },
                null,
                null,
                null,
                null,
                ITEM_NAME + " ASC"
        );
    }

    /**
     * UPDATE:
     * Changes the name and quantity of an existing item.
     */
    public boolean updateInventoryItem(
            int itemId,
            String itemName,
            int quantity) {
        if (itemId <= 0 || itemName == null
                || itemName.trim().isEmpty() || quantity < 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ITEM_NAME, itemName);
        values.put(ITEM_QUANTITY, quantity);

        int rowsUpdated = db.update(
                TABLE_INVENTORY,
                values,
                ITEM_ID + " = ?",
                new String[]{String.valueOf(itemId)}
        );

        return rowsUpdated > 0;
    }

    /**
     * DELETE:
     * Removes an inventory item from the database.
     */
    public boolean deleteInventoryItem(int itemId) {

        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_INVENTORY,
                ITEM_ID + " = ?",
                new String[]{String.valueOf(itemId)}
        );

        return rowsDeleted > 0;
    }
    public void debugListUsers() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor passwordCursor = db.query(
                TABLE_USERS,
                new String[]{PASSWORD},
                USERNAME + " = ?",
                new String[]{"matt"},
                null, null, null
        )) {
            if (passwordCursor.moveToFirst()) {
                String stored = passwordCursor.getString(0);

                android.util.Log.d("USER_CHECK",
                        "Password stored as PBKDF2: " +
                                (stored != null &&
                                        stored.startsWith("pbkdf2_sha256$")));
            }
        }

        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID, USERNAME},
                null, null, null, null, null
        )) {
            android.util.Log.d("USER_CHECK",
                    "Total accounts: " + cursor.getCount());

            while (cursor.moveToNext()) {
                android.util.Log.d("USER_CHECK",
                        "ID: " + cursor.getInt(0)
                                + " | Username: " + cursor.getString(1));
            }
        }
    }

} // Closes DatabaseHelper class
