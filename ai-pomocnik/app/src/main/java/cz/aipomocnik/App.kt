package cz.aipomocnik

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        // Odpovědi: vysoká důležitost, aby vyskočily nahoře na obrazovce (heads-up)
        // a nebylo potřeba přepínat do jiné aplikace.
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ANSWER, "Odpovědi", NotificationManager.IMPORTANCE_HIGH)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_STATUS, "Stav (přemýšlím…)", NotificationManager.IMPORTANCE_LOW)
        )
    }

    companion object {
        const val CHANNEL_ANSWER = "answer"
        const val CHANNEL_STATUS = "status"

        /** Požadavky na Clauda běží jeden po druhém mimo hlavní vlákno. */
        val worker: ExecutorService = Executors.newSingleThreadExecutor()
    }
}
