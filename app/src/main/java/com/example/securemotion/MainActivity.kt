package com.example.securemotion

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var storage: StorageManager
    private val transport: AlarmTransport = MockDevice()
    private var currentState: AlarmState = AlarmState.DISARMED

    private lateinit var tvGreeting: TextView
    private lateinit var tvAlarmState: TextView
    private lateinit var tvAlarmSubtitle: TextView
    private lateinit var tvMockResponse: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        storage = StorageManager(this)

        val extraName = intent.getStringExtra("EXTRA_USERNAME")
        val username = if (!extraName.isNullOrBlank()) extraName else storage.getUsername()
        storage.saveUsername(username)

        tvGreeting = findViewById(R.id.   tvGreeting)
        tvAlarmState = findViewById(R.id.tvAlarmState)
        tvAlarmSubtitle = findViewById(R.id.tvAlarmSubtitle)
        tvMockResponse = findViewById(R.id.tvMockResponse)

        val btnArm = findViewById<Button>(R.id.btnArm)
        val btnDisarm = findViewById<Button>(R.id.btnDisarm)
        val btnSimulateMotion = findViewById<Button>(R.id.btnSimulateMotion)
        val btnHistory = findViewById<Button>(R.id.btnHistory)

        tvGreeting.text = "Hola, $username"
        currentState = storage.getAlarmState()
        renderAlarmState(currentState)

        btnArm.setOnClickListener {
            transport.sendCommand("ARM", currentState) { response ->
                if (response == "STATUS=ARMED") {
                    currentState = AlarmState.ARMED
                    storage.saveAlarmState(currentState)
                    renderAlarmState(currentState)
                    tvMockResponse.text = response
                    storage.addEvent(
                        AlarmEvent(
                            type = "Alarma armada",
                            detail = "${AlarmEvent.nowFormatted()} • $response",
                            timestamp = AlarmEvent.nowFormatted()
                        )
                    )
                }
            }
        }

        btnDisarm.setOnClickListener {
            transport.sendCommand("DISARM", currentState) { response ->
                if (response == "STATUS=DISARMED") {
                    currentState = AlarmState.DISARMED
                    storage.saveAlarmState(currentState)
                    renderAlarmState(currentState)
                    tvMockResponse.text = response
                    storage.addEvent(
                        AlarmEvent(
                            type = "Alarma desarmada",
                            detail = "${AlarmEvent.nowFormatted()} • $response",
                            timestamp = AlarmEvent.nowFormatted()
                        )
                    )
                }
            }
        }

        btnSimulateMotion.setOnClickListener {
            transport.sendCommand("SIMULATE_MOTION", currentState) { response ->
                tvMockResponse.text = response
                if (response == "ALERT=MOTION_DETECTED") {
                    storage.addEvent(
                        AlarmEvent(
                            type = "Movimiento detectado",
                            detail = "${AlarmEvent.nowFormatted()} • $response",
                            timestamp = AlarmEvent.nowFormatted()
                        )
                    )
                } else {
                    storage.addEvent(
                        AlarmEvent(
                            type = "Intento de movimiento (desarmada)",
                            detail = "${AlarmEvent.nowFormatted()} • $response",
                            timestamp = AlarmEvent.nowFormatted()
                        )
                    )
                }
            }
        }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistorialActivity::class.java))
        }
    }

    private fun renderAlarmState(state: AlarmState) {
        when (state) {
            AlarmState.ARMED -> {
                tvAlarmState.text = "ALARMA ARMADA"
                tvAlarmSubtitle.text = "Sensores activos en espera de movimiento"
            }
            AlarmState.DISARMED -> {
                tvAlarmState.text = "ALARMA DESARMADA"
                tvAlarmSubtitle.text = "El monitoreo está en pausa"
            }
        }
    }
}