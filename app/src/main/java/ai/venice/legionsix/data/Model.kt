package ai.venice.legionsix.data

import java.util.Calendar

data class LogEntry(
    val id: Long,
    val time: Long,
    val key: String,
    val name: String,
    val block: Int,
    val week: Int,
    val rpe: Int,
    val note: String,
    val floor: Boolean
)

data class AppState(
    val onboarded: Boolean = false,
    val block: Int = 1,
    val week: Int = 1,
    val dayOverride: String? = null,
    val floor: Boolean = false,
    val partner: Boolean = false,
    val voice: Boolean = true,
    val sound: Boolean = true,
    val logs: List<LogEntry> = emptyList(),
    val gates: Map<Int, List<Boolean>> = emptyMap()
)

val dayKeys = listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")

val dayNames = mapOf(
    "mon" to "Mon", "tue" to "Tue", "wed" to "Wed", "thu" to "Thu",
    "fri" to "Fri", "sat" to "Sat", "sun" to "Sun"
)

fun todayKey(): String = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.MONDAY -> "mon"
    Calendar.TUESDAY -> "tue"
    Calendar.WEDNESDAY -> "wed"
    Calendar.THURSDAY -> "thu"
    Calendar.FRIDAY -> "fri"
    Calendar.SATURDAY -> "sat"
    else -> "sun"
}

fun sameDay(a: Long, b: Long): Boolean {
    val ca = Calendar.getInstance().apply { timeInMillis = a }
    val cb = Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR) &&
        ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR)
}
