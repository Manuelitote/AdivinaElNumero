package com.taller.adivinanumero

//Manuel Campos
//Cédula 8-1022-1118
//Grupo:  1SF241

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Pantallas
    private lateinit var layoutInicio: LinearLayout
    private lateinit var layoutJuego: LinearLayout
    private lateinit var layoutResultado: LinearLayout
    private lateinit var layoutRanking: LinearLayout

    // Vistas
    private lateinit var etNombre: EditText
    private lateinit var etNumero: EditText
    private lateinit var tvMensaje: TextView
    private lateinit var tvIntentos: TextView
    private lateinit var tvCronometro: TextView
    private lateinit var tvResultado: TextView
    private lateinit var tvNombreJugador: TextView
    private lateinit var tvRankingLista: TextView

    // Variables del juego
    private var numeroSecreto = 0
    private var intentos = 3
    private var segundos = 0
    private var corriendo = false
    private var nombreActual = ""
    private var juegoTerminado = false

    // Ranking
    data class Jugador(val nombre: String, val tiempo: String, val gano: Boolean)
    private val ranking = mutableListOf<Jugador>()

    // Cronometro
    private val handler = Handler(Looper.getMainLooper())
    private val cronometro = object : Runnable {
        override fun run() {
            segundos++
            val m = segundos / 60
            val s = segundos % 60
            tvCronometro.text = String.format("%02d:%02d", m, s)
            if (corriendo) handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Pantallas
        layoutInicio    = findViewById(R.id.layoutInicio)
        layoutJuego     = findViewById(R.id.layoutJuego)
        layoutResultado = findViewById(R.id.layoutResultado)
        layoutRanking   = findViewById(R.id.layoutRanking)

        // Vistas
        etNombre        = findViewById(R.id.etNombreJugador)
        etNumero        = findViewById(R.id.etNumero)
        tvMensaje       = findViewById(R.id.tvMensaje)
        tvIntentos      = findViewById(R.id.tvIntentosRestantes)
        tvCronometro    = findViewById(R.id.tvCronometro)
        tvResultado     = findViewById(R.id.tvTituloResultado)
        tvNombreJugador = findViewById(R.id.tvNombreJugador)
        tvRankingLista  = findViewById(R.id.tvRankingLista)

        // Botones
        findViewById<Button>(R.id.btnIniciar).setOnClickListener { iniciarJuego() }
        findViewById<Button>(R.id.btnValidar).setOnClickListener { validarIntento() }
        findViewById<Button>(R.id.btnJugarDeNuevo).setOnClickListener { volverAlInicio() }
        findViewById<Button>(R.id.btnVerRanking).setOnClickListener { mostrarRanking() }
        findViewById<Button>(R.id.btnVerRankingResultado).setOnClickListener { mostrarRanking() }
        findViewById<Button>(R.id.btnCerrarRanking).setOnClickListener { cerrarRanking() }
    }

    private fun iniciarJuego() {
        nombreActual = etNombre.text.toString().trim()
        if (nombreActual.isEmpty()) {
            Toast.makeText(this, "Escribe tu nombre", Toast.LENGTH_SHORT).show()
            return
        }

        numeroSecreto = (1..100).random()
        intentos = 3
        segundos = 0
        corriendo = true
        juegoTerminado = false

        tvNombreJugador.text = "Jugador: $nombreActual"
        tvMensaje.text = "Adivina el numero entre 1 y 100"
        tvIntentos.text = "Intentos restantes: 3 / 3"
        tvCronometro.text = "00:00"
        etNumero.text.clear()

        layoutInicio.visibility    = View.GONE
        layoutJuego.visibility     = View.VISIBLE
        layoutResultado.visibility = View.GONE
        layoutRanking.visibility   = View.GONE

        handler.post(cronometro)
    }

    private fun validarIntento() {
        val numero = etNumero.text.toString().toIntOrNull()

        if (numero == null || numero < 1 || numero > 100) {
            Toast.makeText(this, "Ingresa un numero valido entre 1 y 100", Toast.LENGTH_SHORT).show()
            return
        }

        // while para controlar intentos
        var procesado = false
        while (intentos > 0 && !procesado) {
            intentos--
            procesado = true
        }

        tvIntentos.text = "Intentos restantes: $intentos / 3"
        etNumero.text.clear()

        when {
            numero == numeroSecreto -> {
                corriendo = false
                juegoTerminado = true
                ranking.add(Jugador(nombreActual, tvCronometro.text.toString(), true))
                tvResultado.text = "GANASTE!\nEl numero era $numeroSecreto\nTiempo: ${tvCronometro.text}"
                layoutJuego.visibility     = View.GONE
                layoutResultado.visibility = View.VISIBLE
            }
            intentos == 0 -> {
                corriendo = false
                juegoTerminado = true
                ranking.add(Jugador(nombreActual, tvCronometro.text.toString(), false))
                tvResultado.text = "PERDISTE!\nEl numero era $numeroSecreto\nTiempo: ${tvCronometro.text}"
                layoutJuego.visibility     = View.GONE
                layoutResultado.visibility = View.VISIBLE
            }
            numero < numeroSecreto -> {
                val pista = if (numeroSecreto - numero <= 10) "Casi! El numero es un poco mayor que $numero" else "El numero es MAYOR que $numero"
                tvMensaje.text = pista
            }
            else -> {
                val pista = if (numero - numeroSecreto <= 10) "Casi! El numero es un poco menor que $numero" else "El numero es MENOR que $numero"
                tvMensaje.text = pista
            }
        }
    }

    private fun mostrarRanking() {
        layoutInicio.visibility    = View.GONE
        layoutJuego.visibility     = View.GONE
        layoutResultado.visibility = View.GONE
        layoutRanking.visibility   = View.VISIBLE

        if (ranking.isEmpty()) {
            tvRankingLista.text = "Aun no hay partidas jugadas."
            return
        }

        val sb = StringBuilder()
        ranking.forEachIndexed { i, j ->
            val resultado = if (j.gano) "Gano" else "Perdio"
            sb.appendLine("${i + 1}. ${j.nombre} - $resultado - Tiempo: ${j.tiempo}")
        }
        tvRankingLista.text = sb.toString()
    }

    private fun cerrarRanking() {
        layoutRanking.visibility = View.GONE
        when {
            juegoTerminado -> layoutResultado.visibility = View.VISIBLE
            else           -> layoutInicio.visibility    = View.VISIBLE
        }
    }

    private fun volverAlInicio() {
        corriendo = false
        juegoTerminado = false
        layoutInicio.visibility    = View.VISIBLE
        layoutJuego.visibility     = View.GONE
        layoutResultado.visibility = View.GONE
        layoutRanking.visibility   = View.GONE
        etNombre.text.clear()
    }
}