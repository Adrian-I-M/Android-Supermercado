package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.model.ItemCarrito;
import com.example.myapplication.model.Producto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FreshMarketDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "freshmarket_local.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla carrito_local
    private static final String TABLA_CARRITO = "carrito_local";
    private static final String COL_CARRITO_ID_LOCAL = "id_local";
    private static final String COL_CARRITO_PRODUCTO_ID = "producto_id";
    private static final String COL_CARRITO_NOMBRE = "nombre";
    private static final String COL_CARRITO_PRECIO = "precio";
    private static final String COL_CARRITO_CANTIDAD = "cantidad";
    private static final String COL_CARRITO_IMAGEN_URL = "imagen_url";

    // Tabla favoritos_local
    private static final String TABLA_FAVORITOS = "favoritos_local";
    private static final String COL_FAV_PRODUCTO_ID = "producto_id";
    private static final String COL_FAV_NOMBRE = "nombre";
    private static final String COL_FAV_PRECIO = "precio";
    private static final String COL_FAV_CATEGORIA = "categoria";
    private static final String COL_FAV_IMAGEN_URL = "imagen_url";

    public FreshMarketDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlCarrito = "CREATE TABLE " + TABLA_CARRITO + " ("
                + COL_CARRITO_ID_LOCAL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CARRITO_PRODUCTO_ID + " INTEGER UNIQUE NOT NULL, "
                + COL_CARRITO_NOMBRE + " TEXT NOT NULL, "
                + COL_CARRITO_PRECIO + " REAL NOT NULL, "
                + COL_CARRITO_CANTIDAD + " INTEGER NOT NULL, "
                + COL_CARRITO_IMAGEN_URL + " TEXT"
                + ")";

        String sqlFavoritos = "CREATE TABLE " + TABLA_FAVORITOS + " ("
                + COL_FAV_PRODUCTO_ID + " INTEGER PRIMARY KEY, "
                + COL_FAV_NOMBRE + " TEXT NOT NULL, "
                + COL_FAV_PRECIO + " REAL NOT NULL, "
                + COL_FAV_CATEGORIA + " TEXT, "
                + COL_FAV_IMAGEN_URL + " TEXT"
                + ")";

        db.execSQL(sqlCarrito);
        db.execSQL(sqlFavoritos);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CARRITO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_FAVORITOS);
        onCreate(db);
    }

    // ==================== CARRITO ====================

    public void agregarAlCarrito(Producto p, int cantidad) {
        if (p == null || cantidad <= 0) return;

        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.query(
                TABLA_CARRITO,
                new String[]{COL_CARRITO_CANTIDAD},
                COL_CARRITO_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(p.getId())},
                null, null, null
        )) {
            ContentValues values = new ContentValues();
            values.put(COL_CARRITO_NOMBRE, p.getNombre());
            values.put(COL_CARRITO_PRECIO, p.getPrecio());
            values.put(COL_CARRITO_IMAGEN_URL, p.getImagenUrl());

            if (cursor.moveToFirst()) {
                int actual = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARRITO_CANTIDAD));
                values.put(COL_CARRITO_CANTIDAD, actual + cantidad);
                db.update(
                        TABLA_CARRITO,
                        values,
                        COL_CARRITO_PRODUCTO_ID + " = ?",
                        new String[]{String.valueOf(p.getId())}
                );
            } else {
                values.put(COL_CARRITO_PRODUCTO_ID, p.getId());
                values.put(COL_CARRITO_CANTIDAD, cantidad);
                db.insert(TABLA_CARRITO, null, values);
            }
        }
    }

    public List<ItemCarrito> obtenerCarrito() {
        List<ItemCarrito> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLA_CARRITO,
                null,
                null, null, null, null,
                COL_CARRITO_ID_LOCAL + " ASC"
        )) {
            while (cursor.moveToNext()) {
                int idLocal = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARRITO_ID_LOCAL));
                int productoId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARRITO_PRODUCTO_ID));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_CARRITO_NOMBRE));
                double precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CARRITO_PRECIO));
                int cantidad = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CARRITO_CANTIDAD));
                String imagenUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_CARRITO_IMAGEN_URL));

                lista.add(new ItemCarrito(idLocal, productoId, nombre, precio, cantidad, imagenUrl));
            }
        }
        return lista;
    }

    public void actualizarCantidadCarrito(int productoId, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarDelCarrito(productoId);
            return;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CARRITO_CANTIDAD, nuevaCantidad);
        db.update(
                TABLA_CARRITO,
                values,
                COL_CARRITO_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    public void eliminarDelCarrito(int productoId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(
                TABLA_CARRITO,
                COL_CARRITO_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    public void vaciarCarrito() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLA_CARRITO, null, null);
    }

    public int obtenerTotalArticulosCarrito() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_CARRITO_CANTIDAD + "), 0) FROM " + TABLA_CARRITO,
                null
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    public double obtenerTotalPrecioCarrito() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_CARRITO_PRECIO + " * " + COL_CARRITO_CANTIDAD + "), 0) FROM " + TABLA_CARRITO,
                null
        )) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0.0;
        }
    }

    // ==================== FAVORITOS ====================

    public void alternarFavorito(Producto p) {
        if (p == null) return;
        if (esFavorito(p.getId())) {
            eliminarFavorito(p.getId());
        } else {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_FAV_PRODUCTO_ID, p.getId());
            values.put(COL_FAV_NOMBRE, p.getNombre());
            values.put(COL_FAV_PRECIO, p.getPrecio());
            values.put(COL_FAV_CATEGORIA, p.getCategoria());
            values.put(COL_FAV_IMAGEN_URL, p.getImagenUrl());
            db.insertWithOnConflict(TABLA_FAVORITOS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    public void eliminarFavorito(int productoId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(
                TABLA_FAVORITOS,
                COL_FAV_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    public boolean esFavorito(int productoId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLA_FAVORITOS,
                new String[]{COL_FAV_PRODUCTO_ID},
                COL_FAV_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)},
                null, null, null
        )) {
            return cursor.moveToFirst();
        }
    }

    public Set<Integer> obtenerIdsFavoritos() {
        Set<Integer> ids = new HashSet<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLA_FAVORITOS,
                new String[]{COL_FAV_PRODUCTO_ID},
                null, null, null, null, null
        )) {
            while (cursor.moveToNext()) {
                ids.add(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAV_PRODUCTO_ID)));
            }
        }
        return ids;
    }

    public List<Producto> obtenerFavoritos() {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLA_FAVORITOS,
                null,
                null, null, null, null,
                COL_FAV_NOMBRE + " ASC"
        )) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAV_PRODUCTO_ID));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_FAV_NOMBRE));
                double precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FAV_PRECIO));
                String categoria = cursor.getString(cursor.getColumnIndexOrThrow(COL_FAV_CATEGORIA));
                String imagenUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_FAV_IMAGEN_URL));

                Producto p = new Producto();
                p.setId(id);
                p.setNombre(nombre);
                p.setDescripcion("");
                p.setCategoria(categoria);
                p.setPrecio(precio);
                p.setStock(1);
                p.setImagenUrl(imagenUrl);
                lista.add(p);
            }
        }
        return lista;
    }

    // ==================== PUENTES COMPATIBILIDAD ====================

    public void agregarOActualizarCarrito(int productoId, String nombre, double precio, int cantidad, String imagenUrl) {
        Producto p = new Producto();
        p.setId(productoId);
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setImagenUrl(imagenUrl);
        agregarAlCarrito(p, cantidad);
    }

    public void agregarFavorito(int productoId, String nombre, double precio, String categoria, String imagenUrl) {
        Producto p = new Producto();
        p.setId(productoId);
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setCategoria(categoria);
        p.setImagenUrl(imagenUrl);
        if (!esFavorito(productoId)) {
            alternarFavorito(p);
        }
    }
}