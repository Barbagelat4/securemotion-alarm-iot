package com.example.securemotion

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AlarmState {
    ARMED,
    DISARMED
}

data class AlarmEvent(
    val type: String,
    val detail: String,
    val timestamp: String
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("type", type)
        put("detail", detail)
        put("timestamp", timestamp)
    }

    companion object {
        fun fromJson(obj: JSONObject): AlarmEvent = AlarmEvent(
            type = obj.optString("type", "Evento"),
            detail = obj.optString("detail", ""),
            timestamp = obj.optString("timestamp", "")
        )

        fun nowFormatted(): String {
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}

interface AlarmTransport {
    fun sendCommand(command: String, currentState: AlarmState, callback: (String) -> Unit)
}

class MockDevice : AlarmTransport {
    private val handler = Handler(Looper.getMainLooper())

    override fun sendCommand(command: String, currentState: AlarmState, callback: (String) -> Unit) {
        val cleanCmd = command.trim().uppercase()
        handler.postDelayed({
            val response = when (cleanCmd) {
                "ARM" -> "STATUS=ARMED"
                "DISARM" -> "STATUS=DISARMED"
                "SIMULATE_MOTION" -> {
                    if (currentState == AlarmState.ARMED) {
                        "ALERT=MOTION_DETECTED"
                    } else {
                        "ERROR=ALARM_DISARMED"
                    }
                }
                else -> "ERROR=UNKNOWN_COMMAND"
            }
            callback(response)
        }, 250L)
    }
}