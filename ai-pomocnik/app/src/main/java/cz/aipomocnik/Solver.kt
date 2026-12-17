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
            val reply = try {
                Claude.ask(Settings.apiKey(app), promptOverride ?: Settings.prompt(app), jpeg)
            } catch (e: Throwable) {
                Reply("Neočekávaná chyba: ${e.javaClass.simpleName}: ${e.message}", true, null)
            }
            reply.usage?.let { UsageLog.add(app, it) }
            Notifier.answer(app, reply)
        }
    }
}
