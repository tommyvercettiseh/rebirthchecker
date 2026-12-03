package nl.hes.rebirthchecker

import android.content.Context

data class RotationSnapshot(
    val currentIndex: Int,
    val currentMap: String,
    val nextMap: String,
    val laterMap: String,
    val remainingSeconds: Long
)

object RotationState {
    fun durationSeconds(context: Context): Long = context.getSharedPreferences("rotation", Context.MODE_PRIVATE).getLong("duration_seconds", 600L).coerceIn(60L, 3600L)

    private const val PREFS = "rotation"
    private const val KEY_ANCHOR = "anchor_epoch_ms"
    private const val KEY_INDEX = "anchor_index"

    private val defaults = listOf("Rebirth Island", "Fortune's Keep", "Haven's Hollow")

    fun maps(context: Context): List<String> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val count = p.getInt("map_count", 3).coerceIn(2, 12)
        return (0 until count).map { i -> p.getString("map_name_$i", defaults.getOrElse(i) { "Map ${i + 1}" }) ?: "Map ${i + 1}" }
    }

    fun setMapName(context: Context, index: Int, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("map_name_$index", name.trim().ifEmpty { defaults.getOrElse(index) { "Map ${index + 1}" } }).apply()
    }

    fun setMapImageUri(context: Context, index: Int, uri: String?) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("map_image_$index", uri).apply()
    }

    fun mapImageUri(context: Context, index: Int): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("map_image_$index", null)

    fun calibrate(context: Context, currentIndex: Int, remainingSeconds: Long) {
        val durationSeconds = durationSeconds(context)
        val remaining = remainingSeconds.coerceIn(0L, durationSeconds)
        val elapsedInMap = durationSeconds - remaining
        val anchor = System.currentTimeMillis() - elapsedInMap * 1000L

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_ANCHOR, anchor)
            .putInt(KEY_INDEX, currentIndex.coerceIn(0, maps(context).lastIndex))
            .apply()
    }

    fun isCalibrated(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).contains(KEY_ANCHOR)

    fun snapshot(context: Context, now: Long = System.currentTimeMillis()): RotationSnapshot {
        val maps = maps(context)
        val durationSeconds = durationSeconds(context)
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val anchor = p.getLong(KEY_ANCHOR, now)
        val anchorIndex = p.getInt(KEY_INDEX, 0)
        val elapsed = ((now - anchor) / 1000L).coerceAtLeast(0L)
        val completed = elapsed / durationSeconds
        val intoMap = elapsed % durationSeconds
        val index = ((anchorIndex + completed) % maps.size).toInt()

        return RotationSnapshot(
            currentIndex = index,
            currentMap = maps[index],
            nextMap = maps[(index + 1) % maps.size],
            laterMap = maps[(index + 2) % maps.size],
            remainingSeconds = durationSeconds - intoMap
        )
    }
}

