package app.forma.data

import app.forma.domain.model.WeightEntry
import app.forma.domain.model.WeightTrend

/**
 * On-device weight history: `epochDay|weightKg` rows separated by `;`.
 * Malformed rows are skipped; a valid row for a repeated day wins.
 */
object WeightLogCodec {

    const val MaxEntries: Int = WeightTrend.MaxEntries

    private const val ROW = ';'
    private const val FIELD = '|'

    fun encode(entries: List<WeightEntry>): String =
        WeightTrend.normalize(entries)
            .joinToString(ROW.toString()) { entry ->
                "${entry.epochDay}$FIELD${entry.weightKg}"
            }

    fun decode(raw: String?): List<WeightEntry> =
        raw.orEmpty()
            .split(ROW)
            .mapNotNull(::decodeRow)
            .let(WeightTrend::normalize)

    private fun decodeRow(row: String): WeightEntry? {
        val parts = row.split(FIELD)
        if (parts.size != 2) return null
        val epochDay = parts[0].toLongOrNull()?.takeIf { it > 0L } ?: return null
        val weight = parts[1].toIntOrNull() ?: return null
        return WeightEntry(epochDay = epochDay, weightKg = weight)
    }
}
