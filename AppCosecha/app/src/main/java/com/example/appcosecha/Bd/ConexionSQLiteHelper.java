package com.example.appcosecha.Bd;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.appcosecha.Bd.utilidades.Utilidades;

public class ConexionSQLiteHelper extends SQLiteOpenHelper {

    public ConexionSQLiteHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(Utilidades.CREAR_TABLA_USUARIOS);
        db.execSQL(Utilidades.CREAR_TABLA_PERSONAS_NISIRA);
        db.execSQL(Utilidades.CREAR_TABLA_PROGRAMACION);
        db.execSQL(Utilidades.CREAR_TABLA_GRUPOS);
        db.execSQL(Utilidades.CREAR_TABLA_DETALLE_GRUPOS);
        db.execSQL(Utilidades.CREAR_TABLA_AVANCE);
        db.execSQL(Utilidades.CREAR_TABLA_DETALLE_AVANCE);
        db.execSQL(Utilidades.CREAR_TABLA_VARIEDAD);
        db.execSQL(Utilidades.CREAR_TABLA_AVANCE_JABERO);
        db.execSQL(Utilidades.CREAR_TABLA_DETALLE_AVANCE_JABERO);
        db.execSQL(Utilidades.CREAR_TABLA_AVANCE_ACOPIADOR);
        db.execSQL(Utilidades.CREAR_TABLA_DETALLE_AVANCE_ACOPIADOR);
        db.execSQL(Utilidades.CREAR_TABLA_BLOQUEOS);
        db.execSQL(Utilidades.CREAR_TABLA_PLACAS);
        db.execSQL(Utilidades.CREAR_TABLA_FORMATOPACKING);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versionAntigua, int versionNueva) {
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_USUARIOS);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_PERSONAS_NISIRA);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_PROGRAMACION);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_GRUPOS);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_DETALLE_GRUPOS);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_AVANCE);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_DETALLE_AVANCE);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_VARIEDAD);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_AVANCE_JABERO);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_DETALLE_AVANCE_JABERO);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_AVANCE_ACOPIADOR);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_DETALLE_AVANCE_ACOPIADOR);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_BLOQUEOS);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_PLACAS);
        db.execSQL("DROP TABLE IF EXISTS "+Utilidades.TABLA_FORMATOPACKING);
        onCreate(db);
    }
}
