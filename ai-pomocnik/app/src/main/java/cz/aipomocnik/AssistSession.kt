package cz.aipomocnik

import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import java.io.ByteArrayOutputStream

/**
 * Spustí se po dlouhém podržení tlačítka napájení (nebo jiném vyvolání asistenta).
 * Nezobrazuje žádné okno – jen převezme snímek obrazovky, pošle ho Claudovi
 * a hned se zase zavře. Odpověď přijde jako oznámení.
 */
class AssistSession(context: Context) : VoiceInteractionSession(context) {

    private var handled = false

    override fun onCreate() {
        super.onCreate()
        // Žádné vlastní okno přes aktuální aplikaci.
        setUiEnabled(false)
    }

    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        if (showFlags and SHOW_WITH_SCREENSHOT == 0) {
            done(null, "Systém nepředal snímek obrazovky. V nastavení digitálního asistenta zapni „Použít snímek obrazovky“.")
        }
    }

    override fun onHandleScreenshot(screenshot: Bitmap?) {
        if (screenshot == null) {
            done(null, "Snímek obrazovky není k dispozici. V nastavení digitálního asistenta zapni „Použít snímek obrazovky“.")
            return
        }
        val bmp = if (screenshot.config == Bitmap.Config.HARDWARE) {
            screenshot.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            screenshot
        }
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
        done(out.toByteArray(), null)
    }

    private fun done(jpeg: ByteArray?, error: String?) {
        if (handled) return
        handled = true
        if (error != null) {
            Notifier.answer(context, Reply(error, true, null))
        } else {
            Solver.solve(context, jpeg!!)
        }
        finish()
    }
}
