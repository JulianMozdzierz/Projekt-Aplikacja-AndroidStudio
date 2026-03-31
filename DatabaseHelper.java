package com.example.projekt;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;
import android.util.Log;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private Context context;
    private static final String DATABASE_NAME = "baza.db";
    private static final int DATABASE_VERSION = 2;

    // Tabela użytkownika
    private static final String TABLE_USER = "user";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";

    // Tabela produktów
    private static final String TABLE_PRODUKTY = "produkty";
    private static final String COLUMN_PRODUKT_ID = "id";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_NAZWA_PROD = "nazwa";
    private static final String COLUMN_ILOSC = "ilosc";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable =
                "CREATE TABLE " + TABLE_USER +
                        " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_EMAIL + " TEXT, " +
                        COLUMN_PASSWORD + " TEXT);";
        db.execSQL(createUserTable);

        String createProductTable =
                "CREATE TABLE " + TABLE_PRODUKTY +
                        " (" + COLUMN_PRODUKT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_USER_ID + " INTEGER, " +
                        COLUMN_NAZWA_PROD + " TEXT, " +
                        COLUMN_ILOSC + " INTEGER, " +
                        "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COLUMN_ID + ") ON DELETE CASCADE);";
        db.execSQL(createProductTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUKTY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    public void rejestracja(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_EMAIL + " = ?", new String[]{email});

        if (cursor.getCount() > 0) {
            Toast.makeText(context, context.getString(R.string.email_uzyty), Toast.LENGTH_SHORT).show();
            cursor.close();
            db.close();
            return;
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put(COLUMN_EMAIL, email);
        cv.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USER, null, cv);
        if (result == -1) {
            Toast.makeText(context, context.getString(R.string.blad_konto), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, context.getString(R.string.git_konto), Toast.LENGTH_SHORT).show();
        }

        db.close();
    }

    public boolean logowanie(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?", new String[]{email, password});

        boolean isLoggedIn = cursor.getCount() > 0;

        if (isLoggedIn) {
            Toast.makeText(context, context.getString(R.string.lo_in), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, context.getString(R.string.lo_out), Toast.LENGTH_SHORT).show();
        }

        cursor.close();
        db.close();
        return isLoggedIn;
    }

    public void dodajProdukt(int userId, String nazwa, int ilosc) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_ID, userId);
        cv.put(COLUMN_NAZWA_PROD, nazwa);
        cv.put(COLUMN_ILOSC, ilosc);

        long result = db.insert(TABLE_PRODUKTY, null, cv);
        if (result == -1) {
            Toast.makeText(context, context.getString(R.string.blad_dodawania_produktu), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, context.getString(R.string.git_dodawanie_produktu), Toast.LENGTH_SHORT).show();
        }

        db.close();
    }

    public List<String> getProduktyByUserId(int userId) {
        List<String> produkty = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_NAZWA_PROD + ", " + COLUMN_ILOSC +
                        " FROM " + TABLE_PRODUKTY +
                        " WHERE " + COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {
            do {
                String nazwa = cursor.getString(0);
                int ilosc = cursor.getInt(1);
                produkty.add(nazwa + " (ilość: " + ilosc + ")");
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return produkty;
    }

    public int getUserIdByEmail(String email) {
        int userId = -1;
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id FROM user WHERE email = ?", new String[]{email});
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        Log.d("DatabaseHelper", "User ID for email " + email + ": " + userId);
        return userId;
    }

    public void usunProdukt(int userId, String nazwa) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUKTY, COLUMN_USER_ID + " = ? AND " + COLUMN_NAZWA_PROD + " = ?",
                new String[]{String.valueOf(userId), nazwa});
        db.close();
    }
}
