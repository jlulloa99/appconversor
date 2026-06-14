package com.uth.appconversor

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HistorialActivity : AppCompatActivity() {

    private lateinit var listHistorial: ListView
    private lateinit var dbHelper: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        listHistorial = findViewById(R.id.listHistorial)
        dbHelper = DBHelper(this)

        cargarHistorial()

        listHistorial.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(this, "Conversión seleccionada", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cargarHistorial() {
        val lista = dbHelper.obtenerHistorial()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            lista
        )

        listHistorial.adapter = adapter
    }
}