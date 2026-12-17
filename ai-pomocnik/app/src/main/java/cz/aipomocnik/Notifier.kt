package cz.aipomocnik

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Icon

/**
 * Ikona v oznámení ukazuje stav:
 * tři tečky = přemýšlí, kruh = odpověď, písmeno A–F = odpověď je jen to písmeno, vykřičník = chyba.
 */
object Notifier {
    private const val ID_STATUS = 1
    private var nextAnswerId = 100

    fun thinking(ctx: Context) {
        val n = Notification.Builder(ctx, App.CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_thinking)
            .setContentTitle("Přemýšlím…")
            .setProgress(0, 0, true)
            .setOngoing(true)
            .build()
        nm(ctx).notify(ID_STATUS, n)
    }

    fun answer(ctx: Context, reply: Reply) {
        nm(ctx).cancel(ID_STATUS)

        val letter = if (reply.isError) null else AnswerParser.letter(reply.text)
        val builder = Notification.Builder(ctx, App.CHANNEL_ANSWER)
        when {
            reply.isError -> builder.setSmallIcon(R.drawable.ic_error).setContentTitle("Chyba")
            letter != null -> builder.setSmallIcon(letterIcon(letter)).setContentTitle("Odpověď: $letter")
            else -> builder.setSmallIcon(R.drawable.ic_answer).setContentTitle("Odpověď")
        }
        val n = builder
            .setContentText(reply.text)
            // Celý text je vidět po rozbalení oznámení (táhnutím bubliny dolů).
            .setStyle(Notification.BigTextStyle().bigText(reply.text))
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()
        // Každá odpověď má vlastní oznámení, ať se starší nepřepíšou.
        nm(ctx).notify(nextAnswerId++, n)
    }

    /** Ikona s písmenem: bílé písmeno na průhledném pozadí (systém ikonu obarví sám). */
    private fun letterIcon(letter: Char): Icon {
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = size * 0.95f
        }
        val y = size / 2f - (paint.descent() + paint.ascent()) / 2f
        Canvas(bmp).drawText(letter.toString(), size / 2f, y, paint)
        return Icon.createWithBitmap(bmp)
    }

    private fun nm(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)
}
