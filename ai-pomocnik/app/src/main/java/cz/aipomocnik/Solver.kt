package cz.aipomocnik

import android.content.Context

object Solver {
    /** Na pozadí pošle snímek Claudovi s promptem z nastavení a výsledek ukáže v oznámení. */
    fun solve(ctx: Context, jpeg: ByteArray) = run(ctx, jpeg, null)

    /** Testovací dotaz bez obrázku. */
    fun solveText(ctx: Context, prompt: String) = run(ctx, null, prompt)

    private fun run(ctx: Context, jpeg: ByteArray?, promptOverride: String?) {
        val app = ctx.applicationContext
        Notifier.thinking(app)
        App.worker.execute {
            val result = try {
                Claude.ask(Settings.apiKey(app), promptOverride ?: Settings.prompt(app), jpeg)
            } catch (e: Throwable) {
                "Neočekávaná chyba: ${e.javaClass.simpleName}: ${e.message}"
            }
            Notifier.answer(app, result)
        }
    }
}
