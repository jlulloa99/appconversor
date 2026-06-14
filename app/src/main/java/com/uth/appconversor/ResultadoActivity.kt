package com.uth.appconversor

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultadoActivity : AppCompatActivity() {

    private lateinit var tvResultado: TextView
    private lateinit var tvDetalle: TextView
    private lateinit var btnVolver: Button
    private lateinit var dbHelper: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resultado)

        tvResultado = findViewById(R.id.tvResultado)
        tvDetalle = findViewById(R.id.tvDetalle)
        btnVolver = findViewById(R.id.btnVolver)

        dbHelper = DBHelper(this)

        val monto = intent.getDoubleExtra("monto", 0.0)
        val origen = intent.getStringExtra("origen") ?: ""
        val destino = intent.getStringExtra("destino") ?: ""
        val tasa = intent.getDoubleExtra("tasa", 0.0)
        val resultado = intent.getDoubleExtra("resultado", 0.0)

        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        tvResultado.text = "%.2f %s = %.2f %s".format(monto, origen, resultado, destino)

        tvDetalle.text = """
            Moneda origen: $origen
            Moneda destino: $destino
            Monto ingresado: $monto
            Tasa aplicada: $tasa
            Fecha: $fecha
        """.trimIndent()

        dbHelper.guardarConversion(
            origen,
            destino,
            monto,
            resultado,
            tasa,
            fecha
        )

        btnVolver.setOnClickListener {
            finish()
        }
    }
}