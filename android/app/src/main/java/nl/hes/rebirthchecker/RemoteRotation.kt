package nl.hes.rebirthchecker

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object RemoteRotation {
    data class Configuration(val version: Int, val duration: Long, val maps: List<String>)
    fun parse(text: String): Configuration {
        require(text.length <= 16384) { "Rotatiebestand is te groot" }
        val json = JSONObject(text)
        require(json.get("schemaVersion") == 1) { "Onbekend rotatieformaat" }
        val rawVersion = json.get("configVersion")
        val rawDuration = json.get("durationSeconds")
        require(rawVersion is Int && rawDuration is Number && rawDuration.toDouble() == rawDuration.toLong().toDouble()) { "Versie en duur moeten gehele getallen zijn" }
        val version = rawVersion
        val duration = rawDuration.toLong()
        val values = json.getJSONArray("maps")
        require(version > 0 && duration in 60L..3600L && values.length() in 2..12) { "Ongeldige rotatie" }
        val maps = (0 until values.length()).map { values.getString(it).trim() }
        require(maps.all { it.isNotEmpty() && it.length <= 80 } && maps.distinct().size == maps.size) { "Ongeldige mapnamen" }
        return Configuration(version, duration, maps)
    }
    fun fetch(): Configuration {
        val connection = URL("https://raw.githubusercontent.com/tommyvercettiseh/rebirthchecker/main/config/rotation.json").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.instanceFollowRedirects = false
            require(connection.responseCode == 200) { "Online rotatie niet beschikbaar" }
            val bytes = connection.inputStream.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) { val n = stream.read(buffer); if (n < 0) break; require(out.size() + n <= 16384); out.write(buffer,0,n) }
                out.toString("UTF-8")
            }
            return parse(bytes)
        } finally { connection.disconnect() }
    }
    fun apply(context: Context, config: Configuration) {
        val prefs = context.getSharedPreferences("rotation", Context.MODE_PRIVATE)
        require(config.version >= prefs.getInt("config_version", 0)) { "Deze configuratie is ouder dan de bewaarde rotatie" }
        val editor = prefs.edit().putInt("config_version", config.version).putInt("map_count", config.maps.size).putLong("duration_seconds", config.duration).remove("anchor_epoch_ms")
        config.maps.forEachIndexed { index, name ->
            if (prefs.getString("map_name_$index", null) != name) editor.remove("map_image_$index")
            editor.putString("map_name_$index", name)
        }
        editor.apply()
    }
}
