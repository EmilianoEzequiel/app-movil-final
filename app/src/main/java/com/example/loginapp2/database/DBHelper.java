package com.example.loginapp2.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.loginapp2.modelos.User;
import com.readystatesoftware.sqliteasset.SQLiteAssetHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DBHelper extends SQLiteAssetHelper {

    private static final String TAG = "DBHelper";

    private static final String DATABASE_NAME = "app.db";
    private static final int DATABASE_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

        // Forzamos creación/copia al instanciar (comportamiento previo que tenías)
        SQLiteDatabase db = getWritableDatabase();
        if (!checkDatabaseExistence(db)) {
            try {
                copyDatabase(context);
            } catch (IOException e) {
                Log.e(TAG, "Error copiando DB desde assets", e);
            }
        }
    }

    // Activa foreign keys cada vez que se abre la DB
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys = ON;");
            Log.d(TAG, "Foreign keys activadas (PRAGMA foreign_keys = ON)");
        }
    }

    private boolean checkDatabaseExistence(SQLiteDatabase db) {
        String path = db.getPath();
        File file = new File(path);
        return file.exists();
    }

    private void copyDatabase(Context context) throws IOException {
        close();
        OutputStream output = new FileOutputStream(getDatabasePath(context));
        InputStream input = context.getAssets().open("databases/" + DATABASE_NAME);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = input.read(buffer)) > 0) {
            output.write(buffer, 0, length);
        }
        input.close();
        output.flush();
        output.close();
    }

    private String getDatabasePath(Context context) {
        return context.getDatabasePath(DATABASE_NAME).getPath();
    }

    // ---- constantes tablas/columnas ----
    private static final String TABLE_USUARIO = "tabla_usuario";
    private static final String COL_ID = "id_usuario";
    private static final String COL_NOMBRE = "nombre_usuario";
    private static final String COL_PASSWORD = "password";

    private static final String TABLE_MOVIMIENTOS = "movimientos";
    private static final String COL_ID_MOV = "id_movimiento";
    private static final String COL_TIPO = "tipo";
    private static final String COL_MONTO = "monto";
    private static final String COL_CATEGORIA = "categoria";
    private static final String COL_USUARIO_ID = "usuario_id";

    // ---- Usuarios ----
    public User comprobarUsuarioLocal(String nombreUsuario, String password) {
        User user = new User();
        user.setId(-1);

        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIO + " WHERE " + COL_NOMBRE + " = ? AND " + COL_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{nombreUsuario, password});

        if (cursor != null && cursor.moveToFirst()) {
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
            user.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)));
        }

        if (cursor != null) cursor.close();
        db.close();
        return user;
    }

    public long addUser(User user) {
        if (user == null) return -1;

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOMBRE, user.getNombreUsuario());
        values.put(COL_PASSWORD, user.getPassword());

        long id = db.insert(TABLE_USUARIO, null, values);
        db.close();
        return id;
    }

    public User getUserByUsername(String nombreUsuario) {
        User user = new User();
        user.setId(-1);

        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIO + " WHERE " + COL_NOMBRE + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{nombreUsuario});

        if (cursor != null && cursor.moveToFirst()) {
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
            user.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)));
        }

        if (cursor != null) cursor.close();
        db.close();
        return user;
    }

    public User getUserById(long idBusqueda) {
        User user = new User();
        user.setId(-1);

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USUARIO + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(idBusqueda)});

        if (cursor != null && cursor.moveToFirst()) {
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
            user.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)));
        }

        if (cursor != null) cursor.close();
        db.close();
        return user;
    }

    public boolean updatePassword(String nombreUsuario, String nuevaPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, nuevaPassword);

        int rowsUpdated = db.update(TABLE_USUARIO, values, COL_NOMBRE + " = ?", new String[]{nombreUsuario});
        db.close();
        return rowsUpdated > 0;
    }

    public int deleteUser(String nombreUsuario) {
        SQLiteDatabase db = getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_USUARIO, COL_NOMBRE + " = ?", new String[]{nombreUsuario});
        db.close();
        return rowsDeleted;
    }

    // ---- Movimientos ----

    // addMovimiento con manejo de excepciones y log
    public long addMovimiento(String tipo, double monto, String categoria, long usuarioId) {
        long id = -1;
        SQLiteDatabase db = null;
        try {
            // DEBUG log
            Log.d(TAG, "Intentando insertar movimiento: tipo=" + tipo + " monto=" + monto + " categoria=" + categoria + " usuarioId=" + usuarioId);

            // Antes de insertar, comprobamos que el usuario exista (evita fallo por FK)
            User u = getUserById(usuarioId);
            if (u.getId() == -1) {
                Log.e(TAG, "addMovimiento: usuarioId " + usuarioId + " no existe. Abortando insert.");
                return -1;
            }

            db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_TIPO, tipo);
            values.put(COL_MONTO, monto);
            values.put(COL_CATEGORIA, categoria);
            values.put(COL_USUARIO_ID, usuarioId);

            // Intentamos insertar y capturamos excepción si la hay
            id = db.insert(TABLE_MOVIMIENTOS, null, values);
            if (id == -1) {
                Log.e(TAG, "insert returned -1. Posible constraint violation o error SQL.");
            } else {
                Log.d(TAG, "Movimiento insertado con id " + id);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al insertar movimiento", e);
            id = -1;
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
        return id;
    }

    public double getTotalIngresos(long usuarioId) {
        double total = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_MONTO + ") FROM " + TABLE_MOVIMIENTOS +
                " WHERE " + COL_TIPO + " = 'ingreso' AND " + COL_USUARIO_ID + " = ?", new String[]{String.valueOf(usuarioId)});
        if (cursor != null && cursor.moveToFirst()) total = cursor.getDouble(0);
        if (cursor != null) cursor.close();
        db.close();
        return total;
    }

    public double getTotalGastos(long usuarioId) {
        double total = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_MONTO + ") FROM " + TABLE_MOVIMIENTOS +
                " WHERE " + COL_TIPO + " = 'gasto' AND " + COL_USUARIO_ID + " = ?", new String[]{String.valueOf(usuarioId)});
        if (cursor != null && cursor.moveToFirst()) total = cursor.getDouble(0);
        if (cursor != null) cursor.close();
        db.close();
        return total;
    }

    public Cursor getGastosPorCategoria(long usuarioId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT " + COL_CATEGORIA + ", SUM(" + COL_MONTO + ") as total FROM " + TABLE_MOVIMIENTOS +
                        " WHERE " + COL_TIPO + " = 'gasto' AND " + COL_USUARIO_ID + " = ? GROUP BY " + COL_CATEGORIA,
                new String[]{String.valueOf(usuarioId)});
    }
}
