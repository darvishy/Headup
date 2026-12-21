package com.example.system

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.data.WeatherState
import com.example.data.WeatherStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PersianVoiceStatus(val labelFa: String) {
    CHECKING("در حال بررسی..."),
    READY("نصب شده"),
    MISSING_DATA("نیازمند دانلود"),
    ENGINE_UNAVAILABLE("سرویس در دسترس نیست")
}

/**
 * Plays an authentic airplane cabin-style welcome announcement in Persian using
 * a soft synthesized two-tone ding-dong chime followed by Android TextToSpeech
 * configured with the best available female Persian voice.
 */
class CabinAnnouncementManager(private val context: Context) {

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var isInitialized = false

    suspend fun announceWelcome(
        weather: WeatherState,
        onNotice: ((String) -> Unit)? = null
    ) {
        val message = buildWelcomeScript(weather)

        // Ensure TTS is initialized before playing the chime so timing feels seamless
        val engine = ensureTtsReady()
        if (engine == null) {
            onNotice?.invoke("سرویس گفتار (TTS) روی دستگاه در دسترس نیست")
            return
        }

        val persianLocale = Locale.Builder().setLanguage("fa").setRegion("IR").build()
        val langResult = runCatching { engine.isLanguageAvailable(persianLocale) }
            .getOrDefault(TextToSpeech.LANG_MISSING_DATA)

        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Try generic Persian locale before warning user
            val genericFa = Locale.Builder().setLanguage("fa").build()
            val genericRes = runCatching { engine.isLanguageAvailable(genericFa) }
                .getOrDefault(TextToSpeech.LANG_MISSING_DATA)
            if (genericRes == TextToSpeech.LANG_MISSING_DATA || genericRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                onNotice?.invoke("برای پخش خوشامدگویی فارسی، بسته زبان فارسی را در تنظیمات گفتار اندروید نصب کنید")
                return
            }
            configureFemaleFlightAttendantVoice(engine, genericFa)
        } else {
            configureFemaleFlightAttendantVoice(engine, persianLocale)
        }

        // Play warm airplane two-tone cabin chime (G5 -> E5)
        withContext(Dispatchers.IO) {
            playCabinChime()
        }
        delay(220L)

        runCatching {
            engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "peugeot405_cabin_welcome")
        }
    }

    suspend fun checkPersianVoiceStatus(): PersianVoiceStatus {
        val engine = ensureTtsReady() ?: return PersianVoiceStatus.ENGINE_UNAVAILABLE
        val faIr = Locale.Builder().setLanguage("fa").setRegion("IR").build()
        val irRes = runCatching { engine.isLanguageAvailable(faIr) }
            .getOrDefault(TextToSpeech.LANG_MISSING_DATA)
        if (irRes != TextToSpeech.LANG_MISSING_DATA && irRes != TextToSpeech.LANG_NOT_SUPPORTED) {
            return PersianVoiceStatus.READY
        }
        val fa = Locale.Builder().setLanguage("fa").build()
        val faRes = runCatching { engine.isLanguageAvailable(fa) }
            .getOrDefault(TextToSpeech.LANG_MISSING_DATA)
        return if (faRes != TextToSpeech.LANG_MISSING_DATA && faRes != TextToSpeech.LANG_NOT_SUPPORTED) {
            PersianVoiceStatus.READY
        } else {
            PersianVoiceStatus.MISSING_DATA
        }
    }

    fun openInstallPersianVoiceData(): Boolean {
        val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(installIntent); true }.getOrDefault(false)) {
            return true
        }
        if (openTtsSettings()) return true
        return openGoogleTtsStore()
    }

    fun openTtsSettings(): Boolean {
        val candidates = listOf(
            Intent("com.android.settings.TTS_SETTINGS"),
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return false
    }

    fun openGoogleTtsStore(): Boolean {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse(GOOGLE_TTS_MARKET_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(marketIntent); true }.getOrDefault(false)) {
            return true
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(GOOGLE_TTS_PLAY_WEB_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(webIntent); true }.getOrDefault(false)
    }

    private suspend fun ensureTtsReady(): TextToSpeech? {
        if (isInitialized && tts != null) return tts
        return suspendCancellableCoroutine { cont ->
            var localTts: TextToSpeech? = null
            localTts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts = localTts
                    isInitialized = true
                    if (cont.isActive) cont.resume(localTts)
                } else {
                    if (cont.isActive) cont.resume(null)
                }
            }
            cont.invokeOnCancellation {
                // Keep instance managed by shutdown()
            }
        }
    }

    private fun configureFemaleFlightAttendantVoice(engine: TextToSpeech, targetLocale: Locale) {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        runCatching { engine.setAudioAttributes(attributes) }
        runCatching { engine.language = targetLocale }

        val voices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val persianVoices = voices.filter { it.locale.language.equals("fa", ignoreCase = true) }

        val selectedFemaleVoice: Voice? = persianVoices
            .sortedByDescending { voice -> scoreFemaleVoice(voice) }
            .firstOrNull { scoreFemaleVoice(it) > 0 }
            ?: persianVoices.firstOrNull()

        var foundExplicitFemale = false
        if (selectedFemaleVoice != null) {
            runCatching {
                engine.voice = selectedFemaleVoice
                foundExplicitFemale = scoreFemaleVoice(selectedFemaleVoice) >= 10
            }
        }

        // Calm, warm, poised airline cabin announcement cadence
        engine.setSpeechRate(0.87f)
        engine.setPitch(if (foundExplicitFemale) 1.03f else 1.12f)
    }

    private fun scoreFemaleVoice(voice: Voice): Int {
        val name = voice.name.lowercase(Locale.ROOT)
        val features = voice.features?.joinToString(" ")?.lowercase(Locale.ROOT).orEmpty()
        var score = 0

        val explicitlyFemale = name.contains("female") ||
            name.contains("woman") ||
            name.contains("girl") ||
            name.contains("fa-ir-x-fam") ||
            name.contains("fa-ir-x-fah") ||
            name.contains("fa-ir-x-fae") ||
            name.contains("-f-") ||
            name.endsWith("_f") ||
            features.contains("female")

        val explicitlyMale = (!name.contains("female") && name.contains("male")) ||
            name.contains("man") ||
            name.contains("-m-") ||
            name.endsWith("_m") ||
            features.contains("male") && !features.contains("female")

        if (explicitlyFemale) score += 20
        if (explicitlyMale) score -= 20
        if (!voice.isNetworkConnectionRequired) score += 3
        if (voice.quality >= Voice.QUALITY_HIGH) score += 4
        return score
    }

    fun buildWelcomeScript(weather: WeatherState, calendar: Calendar = Calendar.getInstance()): String {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val timeText = if (minute == 0) {
            "ساعت ${persianNumberToWords(hour)}"
        } else {
            "ساعت ${persianNumberToWords(hour)} و ${persianNumberToWords(minute)} دقیقه"
        }

        val weatherText = if (weather.status == WeatherStatus.READY && weather.temperatureC != null) {
            val roundedTemp = weather.temperatureC.roundToInt()
            val tempSpoken = if (roundedTemp < 0) {
                "منفی ${persianNumberToWords(-roundedTemp)}"
            } else {
                persianNumberToWords(roundedTemp)
            }
            "وضعیت جوی ${weather.condition.spokenFor(weather.isDay)} و دمای هوا $tempSpoken درجه سانتی‌گراد می‌باشد."
        } else {
            ""
        }

        return buildString {
            append("مسافرین محترم خودرو پژو چهارصد و پنج. ")
            append("هم‌اکنون ")
            append(timeText)
            append(" است. ")
            if (weatherText.isNotEmpty()) {
                append(weatherText)
                append(' ')
            }
            append("سفر خوبی داشته باشید.")
        }
    }

    private fun playCabinChime() {
        runCatching {
            val sampleRate = 24000
            val tone1Samples = (sampleRate * 0.34f).toInt() // G5
            val gapSamples = (sampleRate * 0.05f).toInt()
            val tone2Samples = (sampleRate * 0.56f).toInt() // E5
            val totalSamples = tone1Samples + gapSamples + tone2Samples
            val buffer = ShortArray(totalSamples)

            fun writeTone(startIdx: Int, count: Int, freqHz: Double, amp: Double) {
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val attack = (i.toDouble() / (sampleRate * 0.012)).coerceAtMost(1.0)
                    val decay = exp(-t * 5.2)
                    val wave = sin(2.0 * PI * freqHz * t) * 0.80 +
                        sin(2.0 * PI * freqHz * 2.0 * t) * 0.14 +
                        sin(2.0 * PI * freqHz * 3.0 * t) * 0.06
                    val sample = (wave * attack * decay * amp * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[startIdx + i] = sample.toShort()
                }
            }

            writeTone(0, tone1Samples, 783.99, 0.34)
            writeTone(tone1Samples + gapSamples, tone2Samples, 659.25, 0.36)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(((totalSamples.toDouble() / sampleRate) * 1000.0).toLong() + 40L)
            track.stop()
            track.release()
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isInitialized = false
    }

    companion object {
        const val GOOGLE_TTS_MARKET_URL = "market://details?id=com.google.android.tts"
        const val GOOGLE_TTS_PLAY_WEB_URL = "https://play.google.com/store/apps/details?id=com.google.android.tts"

        private val ONES = arrayOf(
            "صفر", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه",
            "ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده"
        )
        private val TENS = arrayOf("", "", "بیست", "سی", "چهل", "پنجاه")

        fun persianNumberToWords(value: Int): String {
            val n = value.coerceIn(0, 59)
            if (n < 20) return ONES[n]
            val ten = n / 10
            val one = n % 10
            return if (one == 0) TENS[ten] else "${TENS[ten]} و ${ONES[one]}"
        }
    }
}
