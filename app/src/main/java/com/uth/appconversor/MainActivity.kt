package com.uth.appconversor

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etMonto: EditText
    private lateinit var spOrigen: Spinner
    private lateinit var spDestino: Spinner
    private lateinit var btnConvertir: Button
    private lateinit var btnHistorial: Button
    private lateinit var dbHelper: DBHelper

    private val monedasOrigen = arrayOf("HNL", "GTQ", "NIO", "CRC", "SVC", "PAB", "USD")
    private val monedasDestino = arrayOf("USD")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etMonto = findViewById(R.id.etMonto)
        spOrigen = findViewById(R.id.spOrigen)
        spDestino = findViewById(R.id.spDestino)
        btnConvertir = findViewById(R.id.btnConvertir)
        btnHistorial = findViewById(R.id.btnHistorial)

        dbHelper = DBHelper(this)

        val adapterOrigen = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            monedasOrigen
        )
        adapterOrigen.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spOrigen.adapter = adapterOrigen

        val adapterDestino = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            monedasDestino
        )
        adapterDestino.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spDestino.adapter = adapterDestino

        btnConvertir.setOnClickListener {
            convertirMoneda()
        }

        btnHistorial.setOnClickListener {
            val intent = Intent(this, HistorialActivity::class.java)
            startActivity(intent)
        }
    }

    private fun convertirMoneda() {
        val montoTexto = etMonto.text.toString()

        if (montoTexto.isEmpty()) {
            Toast.makeText(this, "Ingrese un monto", Toast.LENGTH_SHORT).show()
            return
        }

        val monto = montoTexto.toDouble()
        val origen = spOrigen.selectedItem.toString()
        val destino = spDestino.selectedItem.toString()

        val tasa = dbHelper.obtenerTasa(origen, destino)

        if (tasa == 0.0) {
            Toast.makeText(this, "No existe tasa para esta conversión", Toast.LENGTH_SHORT).show()
            return
        }

        val resultado = monto * tasa

        val intent = Intent(this, ResultadoActivity::class.java)
        intent.putExtra("monto", monto)
        intent.putExtra("origen", origen)
        intent.putExtra("destino", destino)
        intent.putExtra("tasa", tasa)
        intent.putExtra("resultado", resultado)

        startActivity(intent)
    }
}