package com.harryai.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.harryai.app.R
import java.util.Locale

class WakeWordService : Service(), RecognitionListener {

    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var running = false

    private var awakeUntil = 0L                 // "Harry" ke baad command ka time
    private var readTarget: Incoming? = null    // jo message padha, reply usi ko
    private var pendingReply: String? = null    // confirm hone tak rukta hai

    private val listen = Runnable { startListening() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID, buildNotification(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
        )
        if (!running) {
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                stopSelf()
                return START_NOT_STICKY
            }
            running = true
            tts = TextToSpeech(this) { status ->
                if (status == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
            }.apply {
                // Bolte waqt mic band, taaki Harry khud ko na sune
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {}
                    override fun onDone(id: String?) = resume(300)
                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) = resume(300)
                })
            }
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                .also { it.setRecognitionListener(this) }
            resume(0)
        }
        // Android 14+ background se mic service restart nahi karne deta
        return START_NOT_STICKY
    }

    private fun resume(delay: Long) {
        main.removeCallbacks(listen)
        if (running) main.postDelayed(listen, delay)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        recognizer?.cancel()
        recognizer?.startListening(intent)
    }

    private fun say(text: String) {
        main.removeCallbacks(listen)
        recognizer?.cancel()
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "harry")
        if (result != TextToSpeech.SUCCESS) resume(500)
    }

    private fun handle(heard: String) {
        val now = System.currentTimeMillis()
        val reply = pendingReply
        if (reply != null) {
            pendingReply = null
            val yes = heard.lowercase().trim(' ', '.') in CONFIRM
            val target = readTarget
            val sent = yes && now < awakeUntil && target != null &&
                NotificationStore.reply(this, target, reply)
            say(if (sent) "Bhej diya" else "Nahi bheja")
            return
        }

        val woken = WakeWordMatcher.command(heard)
        val command = woken ?: if (now < awakeUntil) heard else null
        if (command == null) {
            resume(100)
            return
        }
        awakeUntil = now + WINDOW_MS

        val replyMatch = REPLY.find(command)
        when {
            command.isBlank() -> say("Haan, boliye")
            replyMatch != null -> prepareReply(command.substring(replyMatch.range.last + 1).trim())
            READ.containsMatchIn(command) -> readLatest()
            else -> say("Ye command abhi mujhe nahi aati")
        }
    }

    private fun readLatest() {
        val item = NotificationStore.latest()
        readTarget = item
        say(if (item == null) "Koi naya notification nahi hai" else "${item.sender} ka message: ${item.text}")
    }

    private fun prepareReply(message: String) {
        val target = readTarget
        when {
            target == null -> say("Pehle notification padhne ko boliye")
            target.replyAction == null -> say("Is notification par reply nahi ho sakta")
            message.isEmpty() -> say("Reply ke saath message bhi boliye")
            else -> {
                pendingReply = message
                awakeUntil = System.currentTimeMillis() + 2 * WINDOW_MS
                say("${target.sender} ko bhejun: $message? Haan bhejo, ya cancel boliye")
            }
        }
    }

    override fun onResults(results: Bundle?) {
        val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        if (heard == null) resume(100) else handle(heard)
    }

    override fun onError(error: Int) {
        if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) stopSelf()
        else resume(if (error == SpeechRecognizer.ERROR_NO_MATCH) 100 else 1500)
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    private fun buildNotification(): Notification {
        val channelId = "harry_listening"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channelId, "Harry is listening", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val stop = PendingIntent.getService(
            this, 0, Intent(this, WakeWordService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Harry is listening")
            .setContentText("\"Harry\" boliye")
            .setSmallIcon(R.drawable.ic_mic)
            .setOngoing(true)
            .addAction(0, "Stop", stop)
            .build()
    }

    override fun onDestroy() {
        running = false
        main.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.harryai.app.STOP"
        private const val NOTIFICATION_ID = 42
        private const val WINDOW_MS = 10_000L
        private val REPLY = Regex("reply|रिप्लाई|jawab|जवाब", RegexOption.IGNORE_CASE)
        private val READ = Regex("padh|पढ|प\\u095D|read|notification|नोटिफिकेशन", RegexOption.IGNORE_CASE)
        private val CONFIRM = setOf(
            "haan bhejo", "bhejo", "yes send", "send", "हां भेजो", "हाँ भेजो", "भेजो", "हां भेज दो", "भेज दो"
        )
    }
}