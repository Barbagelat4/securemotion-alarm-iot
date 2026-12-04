package com.example.securemotion

import android.content.Context
import org.json.JSONArray

class StorageManager(context: Context) {
    private val prefs = context.getSharedPreferences("securemotion_prefs", Context.MODE_PRIVATE)

    fun saveUsername(name: String) {
        prefs.edit().putString(KEY_USERNAME, name).apply()
    }

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "Usuario") ?: "Usuario"

    fun saveAlarmState(state: AlarmState) {
        prefs.edit().putString(KEY_ALARM_STATE, state.name).apply()
    }

    fun getAlarmState(): AlarmState {
        val raw = prefs.getString(KEY_ALARM_STATE, AlarmState.DISARMED.name)
        return runCatching { AlarmState.valueOf(raw ?: AlarmState.DISARMED.name) }
            .getOrDefault(AlarmState.DISARMED)
    }

    fun addEvent(event: AlarmEvent) {
        val current = getEvents().toMutableList()
        current.add(0, event)
        val array = JSONArray()
        current.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_EVENTS, array.toString()).apply()
    }

    fun getEvents(): List<AlarmEvent> {
        val raw = prefs.getString(KEY_EVENTS, "[]") ?: "[]"
        val result = mutableListOf<AlarmEvent>()
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                result.add(AlarmEvent.fromJson(array.getJSONObject(i)))
            }
        }
        return result
    }

    companion object {
        private const val KEY_USERNAME = "username"
        private const val KEY_ALARM_STATE = "alarm_state"
        private const val KEY_EVENTS = "events_json"
    }
}