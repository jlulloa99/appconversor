package com.uth.appconversor

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "conversor.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE rates (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                from_code TEXT NOT NULL,
                to_code TEXT NOT NULL,
                rate REAL NOT NULL,
                is_custom INTEGER DEFAULT 0,
                is_favorite INTEGER DEFAULT 0
            )
        """)

        db.execSQL("""
            CREATE TABLE conversions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                from_code TEXT NOT NULL,
                to_code TEXT NOT NULL,
                amount REAL NOT NULL,
                result REAL NOT NULL,
                rate REAL NOT NULL,
                date TEXT NOT NULL,
                is_favorite INTEGER DEFAULT 0
            )
        """)

        insertarTasasIniciales(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS rates")
        db.execSQL("DROP TABLE IF EXISTS conversions")
        onCreate(db)
    }

    private fun insertarTasasIniciales(db: SQLiteDatabase) {
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('HNL', 'USD', 0.040)")
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('GTQ', 'USD', 0.128)")
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('NIO', 'USD', 0.027)")
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('CRC', 'USD', 0.0020)")
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('SVC', 'USD', 0.114)")
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('PAB', 'USD', 1.0)")
        db.execSQL("INSERT INTO rates (from_code, to_code, rate) VALUES ('USD', 'USD', 1.0)")
    }

    fun obtenerTasa(fromCode: String, toCode: String): Double {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT rate FROM rates WHERE from_code = ? AND to_code = ?",
            arrayOf(fromCode, toCode)
        )

        var tasa = 0.0

        if (cursor.moveToFirst()) {
            tasa = cursor.getDouble(0)
        }

        cursor.close()
        return tasa
    }

    fun guardarConversion(
        fromCode: String,
        toCode: String,
        amount: Double,
        result: Double,
        rate: Double,
        date: String
    ) {
        val db = writableDatabase
        val values = ContentValues()

        values.put("from_code", fromCode)
        values.put("to_code", toCode)
        values.put("amount", amount)
        values.put("result", result)
        values.put("rate", rate)
        values.put("date", date)
        values.put("is_favorite", 0)

        db.insert("conversions", null, values)
    }

    fun obtenerHistorial(): ArrayList<String> {
        val lista = ArrayList<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id, from_code, to_code, amount, result, rate, date, is_favorite FROM conversions ORDER BY id DESC",
            null
        )

        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val fromCode = cursor.getString(1)
            val toCode = cursor.getString(2)
            val amount = cursor.getDouble(3)
            val result = cursor.getDouble(4)
            val rate = cursor.getDouble(5)
            val date = cursor.getString(6)
            val favorito = cursor.getInt(7)

            val textoFavorito = if (favorito == 1) "★ Favorito" else "☆ No favorito"

            lista.add(
                "ID: $id\n$amount $fromCode = $result $toCode\nTasa: $rate\nFecha: $date\n$textoFavorito"
            )
        }

        cursor.close()
        return lista
    }

    fun agregarTasaPersonalizada(fromCode: String, toCode: String, rate: Double) {
        val db = writableDatabase
        val values = ContentValues()

        values.put("from_code", fromCode)
        values.put("to_code", toCode)
        values.put("rate", rate)
        values.put("is_custom", 1)
        values.put("is_favorite", 0)

        db.insert("rates", null, values)
    }

    fun marcarConversionFavorita(id: Int) {
        val db = writableDatabase
        db.execSQL("UPDATE conversions SET is_favorite = 1 WHERE id = $id")
    }
}