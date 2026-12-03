package nl.hes.rebirthchecker

import org.junit.Assert.*
import org.junit.Test

class RemoteRotationTest {
    private fun config(duration: String = "600", maps: String = "[\"Rebirth Island\",\"Fortune's Keep\"]", schema: String = "1") =
        """{"schemaVersion":$schema,"configVersion":2,"durationSeconds":$duration,"maps":$maps}"""

    @Test fun acceptsVariableMapCounts() {
        val value = RemoteRotation.parse(config())
        assertEquals(2, value.maps.size)
        assertEquals(600L, value.duration)
        assertEquals("Rebirth Island", value.maps.first())
    }
    @Test fun rejectsUnsafeDuration() {
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config("0")) }
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config("3601")) }
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config("600.5")) }
    }
    @Test fun rejectsEmptyAndDuplicateMaps() {
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config(maps="[]")) }
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config(maps="[\"A\",\"A\"]")) }
    }
    @Test fun rejectsUnknownSchema() {
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config(schema="2")) }
        assertThrows(IllegalArgumentException::class.java) { RemoteRotation.parse(config(schema="1.5")) }
    }
}
