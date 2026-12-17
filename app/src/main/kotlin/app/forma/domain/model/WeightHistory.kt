package app.forma.domain.model

/** One weigh-in. Kept in local time so the trend works entirely offline. */
data class WeightEntry(
    val epochDay: Long,
    val weightKg: Int,
)

/**
 * Rules for keeping body-weight history tidy: one entry per day, oldest first,
 * bounded so a long-lived install stays small.
 */
object WeightTrend {

    const val MaxEntries: Int = 730

    /** Adds or replaces the entry for its day, keeping the list chronological. */
    fun record(entries: List<WeightEntry>, entry: WeightEntry): List<WeightEntry> {
        if (entry.epochDay <= 0L) return normalize(entries)
        val clean = entry.copy(weightKg = entry.weightKg.coerceIn(BodyStats.WeightKg))
        return normalize(entries.filterNot { it.epochDay == clean.epochDay } + clean)
    }

    /** Valid rows only, newest wins for a duplicated day, oldest first. */
    fun normalize(entries: List<WeightEntry>): List<WeightEntry> =
        entries
            .filter { it.epochDay > 0L && it.weightKg in BodyStats.WeightKg }
            .associateBy { it.epochDay }
            .values
            .sortedBy { it.epochDay }
            .takeLast(MaxEntries)

    /**
     * Change in kilograms between the first and latest entries, or null until
     * there are at least two check-ins. Negative means weight went down.
     */
    fun change(entries: List<WeightEntry>): Int? {
        val ordered = normalize(entries)
        if (ordered.size < 2) return null
        return ordered.last().weightKg - ordered.first().weightKg
    }
}
