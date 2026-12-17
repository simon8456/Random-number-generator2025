package cz.aipomocnik

import android.content.Context

object Settings {
    const val DEFAULT_PROMPT =
        "Na obrázku je snímek obrazovky s pracovním listem. Vyřeš úlohy, které na něm vidíš. " +
        "Odpověz česky a co nejstručněji: jen očíslované výsledky/odpovědi k jednotlivým úlohám, " +
        "bez dlouhého vysvětlování. Odpověď se bude číst v malém oznámení na mobilu."

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun apiKey(ctx: Context): String = prefs(ctx).getString("api_key", "")!!.trim()
    fun prompt(ctx: Context): String =
        prefs(ctx).getString("prompt", null)?.takeIf { it.isNotBlank() } ?: DEFAULT_PROMPT

    fun save(ctx: Context, apiKey: String, prompt: String) {
        prefs(ctx).edit()
            .putString("api_key", apiKey.trim())
            .putString("prompt", prompt.trim())
            .apply()
    }
}
