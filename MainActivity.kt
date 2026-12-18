package uz.yoda.assistant

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private val NOM = "Nurfayz"

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private lateinit var button: Button

    private var listening = false
    private var active = false
    private var spoke = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(48, 96, 48, 48)
        root.gravity = Gravity.CENTER_HORIZONTAL

        val title = TextView(this)
        title.text = "YODA"
        title.textSize = 36f
        title.gravity = Gravity.CENTER
        root.addView(title)

        statusView = TextView(this)
        statusView.text = "To'xtatilgan"
        statusView.textSize = 18f
        statusView.gravity = Gravity.CENTER
        statusView.setPadding(0, 24, 0, 24)
        root.addView(statusView)

        button = Button(this)
        button.text = "Ishga tushirish"
        button.setOnClickListener { toggle() }
        root.addView(button)

        logView = TextView(this)
        logView.textSize = 15f
        logView.setTextColor(Color.DKGRAY)
        val scroll = ScrollView(this)
        scroll.setPadding(0, 32, 0, 0)
        scroll.addView(logView)
        root.addView(scroll)

        setContentView(root)

        tts = TextToSpeech(this, this)

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val r = tts?.setLanguage(Locale("uz"))
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("tr"))
            }
        }
    }

    private fun toggle() {
        if (listening) {
            stopAll()
        } else {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
                return
            }
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                log("Telefonda ovozni tanish xizmati yo'q (Google ilovasini o'rnating)")
                return
            }
            listening = true
            active = false
            button.text = "To'xtatish"
            statusView.text = "Eshityapman: 'Salom Yoda' deng"
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(listener)
            listen()
        }
    }

    private fun stopAll() {
        listening = false
        active = false
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
        button.text = "Ishga tushirish"
        statusView.text = "To'xtatilgan"
    }

    private fun listen() {
        if (!listening) return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        try {
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            log("Xato: " + e.message)
        }
    }

    private fun restart() {
        if (!listening) return
        val delay = if (spoke) 2000L else 400L
        spoke = false
        handler.postDelayed({ listen() }, delay)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onError(error: Int) {
            restart()
        }

        override fun onResults(results: Bundle?) {
            val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = list?.firstOrNull()
            if (!text.isNullOrBlank()) {
                handle(text)
            }
            restart()
        }
    }

    private fun norm(s: String): String {
        return s.lowercase(Locale.ROOT)
            .replace("’", "'")
            .replace("ʻ", "'")
            .replace("‘", "'")
            .replace("`", "'")
    }

    private fun handle(raw: String) {
        val t = norm(raw)
        log("Eshitdim: $t")

        if (t.contains("yoda") || t.contains("yo'da")) {
            active = true
            statusView.text = "Faol: buyruq bering"
            say("Salom, $NOM")
            return
        }
        if (!active) return

        when {
            t.contains("chiroq") || t.contains("fonar") -> {
                if (t.contains("o'chir") || t.contains("ochir") || t.contains("yop")) {
                    if (torch(false)) say("Chiroq o'chirildi") else say("Fonar topilmadi")
                } else if (t.contains("yoq")) {
                    if (torch(true)) say("Chiroq yoqildi") else say("Fonar topilmadi")
                } else {
                    say("Chiroqni yoqaymi yoki o'chiraymi")
                }
            }
            t.contains("soat") -> {
                say("Hozir soat " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
            }
            t.contains("sana") || t.contains("nechanchi") -> {
                say("Bugun " + SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()))
            }
            t.contains("youtube") || t.contains("yutub") -> {
                openUrl("https://youtube.com")
                say("YouTube ochildi")
            }
            t.contains("google") || t.contains("gugl") -> {
                openUrl("https://google.com")
                say("Google ochildi")
            }
            t.contains("ovoz") && (t.contains("ko'tar") || t.contains("oshir") || t.contains("baland")) -> {
                volume(true)
                say("Ovoz oshirildi")
            }
            t.contains("ovoz") && (t.contains("pasay") || t.contains("kamayt") || t.contains("past")) -> {
                volume(false)
                say("Ovoz pasaytirildi")
            }
            else -> say("Buyruqni tushunmadim")
        }
    }

    private fun torch(on: Boolean): Boolean {
        return try {
            val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull {
                val c = cm.getCameraCharacteristics(it)
                c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    c.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            }
            if (id == null) {
                false
            } else {
                cm.setTorchMode(id, on)
                true
            }
        } catch (e: Exception) {
            log("Fonar xatosi: " + e.message)
            false
        }
    }

    private fun volume(up: Boolean) {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI
        )
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            log("Ochib bo'lmadi: " + e.message)
        }
    }

    private fun say(text: String) {
        spoke = true
        log("Yoda: $text")
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "yoda")
    }

    private fun log(s: String) {
        logView.text = s + "\n" + logView.text
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
