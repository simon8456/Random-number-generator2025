package cz.aipomocnik

import android.app.Notification
import android.app.NotificationManager
import android.content.Context

object Notifier {
    private const val ID_STATUS = 1
    private var nextAnswerId = 100

    fun thinking(ctx: Context) {
        val n = Notification.Builder(ctx, App.CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Přemýšlím…")
            .setProgress(0, 0, true)
            .setOngoing(true)
            .build()
        nm(ctx).notify(ID_STATUS, n)
    }

    fun answer(ctx: Context, text: String) {
        nm(ctx).cancel(ID_STATUS)
        val n = Notification.Builder(ctx, App.CHANNEL_ANSWER)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Odpověď")
            .setContentText(text)
            // Celý text je vidět po rozbalení oznámení (táhnutím dolů).
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()
        // Každá odpověď má vlastní oznámení, ať se starší nepřepíšou.
        nm(ctx).notify(nextAnswerId++, n)
    }

    private fun nm(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)
}
