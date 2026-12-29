package ai.venice.legionsix.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Prefs(context: Context) {

    private val sp = context.getSharedPreferences("legion", Context.MODE_PRIVATE)

    fun load(): AppState {
        val logs = mutableListOf<LogEntry>()
        runCatching {
            val arr = JSONArray(sp.getString("logs", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                logs += LogEntry(
                    o.getLong("id"), o.getLong("time"), o.getString("key"),
                    o.getString("name"), o.getInt("block"), o.getInt("week"),
                    o.getInt("rpe"), o.optString("note"), o.optBoolean("floor")
                )
            }
        }
        val gates = mutableMapOf<Int, List<Boolean>>()
        runCatching {
            val o = JSONObject(sp.getString("gates", "{}"))
            o.keys().forEach { k ->
                val arr = o.getJSONArray(k)
                gates[k.toInt()] = (0 until arr.length()).map { arr.getBoolean(it) }
            }
        }
        return AppState(
            onboarded = sp.getBoolean("onboarded", false),
            block = sp.getInt("block", 1).coerceIn(1, 3),
            week = sp.getInt("week", 1).coerceIn(1, 12),
            dayOverride = sp.getString("day", null),
            floor = sp.getBoolean("floor", false),
            partner = sp.getBoolean("partner", false),
            voice = sp.getBoolean("voice", true),
            sound = sp.getBoolean("sound", true),
            logs = logs,
            gates = gates
        )
    }

    fun save(s: AppState) {
        val arr = JSONArray()
        s.logs.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("time", it.time); put("key", it.key)
                put("name", it.name); put("block", it.block); put("week", it.week)
                put("rpe", it.rpe); put("note", it.note); put("floor", it.floor)
            })
        }
        val g = JSONObject()
        s.gates.forEach { (k, v) -> g.put(k.toString(), JSONArray(v)) }

        sp.edit()
            .putBoolean("onboarded", s.onboarded)
            .putInt("block", s.block)
            .putInt("week", s.week)
            .putString("day", s.dayOverride)
            .putBoolean("floor", s.floor)
            .putBoolean("partner", s.partner)
            .putBoolean("voice", s.voice)
            .putBoolean("sound", s.sound)
            .putString("logs", arr.toString())
            .putString("gates", g.toString())
            .apply()
    }
}
