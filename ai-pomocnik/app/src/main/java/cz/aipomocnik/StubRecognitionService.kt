package cz.aipomocnik

import android.content.Intent
import android.speech.RecognitionService
import android.speech.SpeechRecognizer

/** Rozpoznávání řeči nepoužíváme – služba existuje jen kvůli požadavku systému. */
class StubRecognitionService : RecognitionService() {
    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) {
        listener?.error(SpeechRecognizer.ERROR_CLIENT)
    }
    override fun onCancel(listener: Callback?) {}
    override fun onStopListening(listener: Callback?) {}
}
