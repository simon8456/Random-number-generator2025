package cz.aipomocnik

import android.content.Context
import java.io.File

/** Jeden záznam spotřeby API. Tokeny přemýšlení jsou započítané v outputTokens. */
data class UsageEntry(
    val time: Long,
    val model: String,
    val withImage: Boolean,
    val inputTokens: Long,
    val cacheReadTokens: Long,
    val cacheWriteTokens: Long,
    val outputTokens: Long,
    val durationMs: Long,
) {
    /** Odhad ceny v dolarech podle ceníku modelu, který odpověděl. */
    val costUsd: Double
        get() {
            val (inPrice, outPrice) = UsageLog.pricePerMillion(model)
            return (inputTokens * inPrice +
                cacheWriteTokens * inPrice * 1.25 +
                cacheReadTokens * inPrice * 0.1 +
                outputTokens * outPrice) / 1_000_000.0
        }

    fun toLine() = listOf(
        time, model, if (withImage) 1 else 0, inputTokens, cacheReadTokens,
        cacheWriteTokens, outputTokens, durationMs,
    ).joinToString("\t")

    companion object {
        fun fromLine(line: String): UsageEntry? {
            val p = line.split("\t")
            if (p.size < 8) return null
            return try {
                UsageEntry(
                    p[0].toLong(), p[1], p[2] == "1", p[3].toLong(), p[4].toLong(),
                    p[5].toLong(), p[6].toLong(), p[7].toLong(),
                )
            } catch (_: NumberFormatException) {
                null
            }
        }
    }
}

/** Záznamy spotřeby v souboru v úložišti aplikace, jeden řádek = jeden dotaz. */
object UsageLog {
    /** Přibližný kurz pro zobrazení v Kč. */
    const val CZK_PER_USD = 22.0

    // Ceny v $ za milion tokenů (vstup, výstup).
    private val prices = mapOf(
        "claude-sonnet-5-5" to (2.0 to 10.0),
        "claude-sonnet-5" to (2.0 to 10.0),
        "claude-opus-5-5" to (4.0 to 20.0),
        "claude-opus-5" to (5.0 to 25.0),
        "claude-opus-4-8" to (5.0 to 25.0),
        "claude-haiku-5-5" to (0.10 to 0.50),
    )

    fun pricePerMillion(model: String): Pair<Double, Double> =
        prices[model] ?: prices.entries.firstOrNull { model.startsWith(it.key) }?.value ?: (2.0 to 10.0)

    private fun file(ctx: Context) = File(ctx.filesDir, "usage.tsv")

    /** Když je otevřená obrazovka aplikace, nechá si dát vědět o novém záznamu. */
    @Volatile
    var onChanged: (() -> Unit)? = null

    fun add(ctx: Context, entry: UsageEntry) {
        synchronized(this) { file(ctx).appendText(entry.toLine() + "\n") }
        onChanged?.invoke()
    }

    @Synchronized
    fun all(ctx: Context): List<UsageEntry> {
        val f = file(ctx)
        if (!f.exists()) return emptyList()
        return f.readLines().mapNotNull { UsageEntry.fromLine(it) }
    }

    @Synchronized
    fun clear(ctx: Context) {
        file(ctx).delete()
    }
}
