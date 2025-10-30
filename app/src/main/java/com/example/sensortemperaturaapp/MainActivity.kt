package com.example.sensortemperaturaapp


import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var tempSensor: Sensor? = null

    private lateinit var tvTemperatura: TextView
    private lateinit var tvEstado: TextView
    private lateinit var btnSimular: Button
    private lateinit var btnHistorial: Button

    private val historial = ArrayDeque<Double>() // guardamos últimas lecturas
    private var temperaturaActual = 25.0 // valor inicial para simulación

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTemperatura = findViewById(R.id.tvTemperatura)
        tvEstado = findViewById(R.id.tvEstado)
        btnSimular = findViewById(R.id.btnSimular)
        btnHistorial = findViewById(R.id.btnHistorial)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)

        if (tempSensor == null) {
            tvEstado.text = "Sensor de temperatura no disponible. Usando modo SIMULACIÓN."
            tvTemperatura.text = "Temperatura actual: %.1f °C".format(temperaturaActual)
        } else {
            tvEstado.text = "Sensor disponible. Esperando lecturas..."
        }

        btnSimular.setOnClickListener {
            // Simula cambio aleatorio entre -2 y +2 grados
            val cambio = Random.nextDouble(-2.0, 2.0)
            temperaturaActual += cambio
            registrarLectura(temperaturaActual)
            tvTemperatura.text = "Temperatura actual: %.1f °C".format(temperaturaActual)
        }

        btnHistorial.setOnClickListener {
            if (historial.isEmpty()) {
                Toast.makeText(this, "No hay lecturas registradas.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val texto = historial.reversed().joinToString(separator = "\n") { "%.1f °C".format(it) }
            // Mostrar simple con Toast (puedes cambiar a Activity/AlertDialog si quieres)
            Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        tempSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_AMBIENT_TEMPERATURE) {
                val temp = it.values[0].toDouble()
                temperaturaActual = temp
                registrarLectura(temp)
                tvTemperatura.text = "Temperatura actual: %.1f °C".format(temp)
                tvEstado.text = "Lectura desde sensor físico."
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // no requerido para la actividad
    }

    private fun registrarLectura(valor: Double) {
        historial.addLast(valor)
        if (historial.size > 10) historial.removeFirst()
    }
}
