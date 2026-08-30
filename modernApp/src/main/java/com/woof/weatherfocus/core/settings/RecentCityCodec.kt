package com.woof.weatherfocus.core.settings

/**
 * Encodes an ordered list of city ids into a single string and back.
 * City ids may contain commas (e.g. "139.69,35.69" for Tokyo), so a plain
 * comma split would corrupt them; this codec escapes separators instead.
 */
object RecentCityCodec {
    private const val SEPARATOR = ','
    private const val ESCAPE = '\\'

    fun encode(ids: List<String>): String = ids.joinToString(SEPARATOR.toString()) { id ->
        id.flatMap { ch ->
            if (ch == SEPARATOR || ch == ESCAPE) listOf(ESCAPE, ch) else listOf(ch)
        }.joinToString("")
    }

    fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var escaped = false
        for (ch in raw) {
            when {
                escaped -> {
                    current.append(ch)
                    escaped = false
                }
                ch == ESCAPE -> escaped = true
                ch == SEPARATOR -> {
                    result += current.toString()
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        if (escaped) current.append(ESCAPE)
        result += current.toString()
        return result
    }
}
