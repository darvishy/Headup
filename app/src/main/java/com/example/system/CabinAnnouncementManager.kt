package com.example.system

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import com.example.data.WeatherState
import com.example.data.WeatherStatus
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsMatchaModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Plays an authentic airplane cabin-style welcome announcement in Persian using
 * a warm synthesized two-tone ding-dong chime followed by the EMBEDDED offline
 * neural Persian female TTS engine (sherpa-onnx + Khadijah Matcha-TTS + Vocos + espeak-ng-data).
 * Zero internet connection or external Android TTS language packs are required.
 */
class CabinAnnouncementManager(private val context: Context) {

    private val engineMutex = Mutex()

    @Volatile
    private var embeddedTts: OfflineTts? = null

    @Volatile
    private var systemTts: TextToSpeech? = null

    @Volatile
    private var systemTtsReady = false

    @Volatile
    private var activeTrack: AudioTrack? = null

    suspend fun announceWelcome(
        weather: WeatherState,
        onNotice: ((String) -> Unit)? = null
    ) {
        val message = buildWelcomeScript(weather)

        val spokenByEmbedded = withContext(Dispatchers.IO) {
            trySpeakWithEmbeddedEngine(message)
        }
        if (spokenByEmbedded) return

        Log.w(TAG, "Embedded Persian TTS unavailable; falling back to system Android TTS")
        speakWithSystemFallback(message, onNotice)
    }

    private suspend fun trySpeakWithEmbeddedEngine(message: String): Boolean {
        return runCatching {
            val engine = ensureEmbeddedEngineReady() ?: return false
            val audio = engine.generate(text = message, sid = 0, speed = EMBEDDED_SPEECH_SPEED)
            val samples = audio.samples
            if (samples.isEmpty()) return false

            // Play authentic two-tone airplane cabin chime (G5 -> E5) immediately before voice
            playCabinChime()
            delay(200L)

            playFloatPcm(samples = samples, sampleRate = audio.sampleRate)
            true
        }.getOrElse { error ->
            Log.e(TAG, "Embedded Persian TTS failed", error)
            false
        }
    }

    private suspend fun ensureEmbeddedEngineReady(): OfflineTts? = engineMutex.withLock {
        embeddedTts?.let { return it }

        // Remove legacy v1 model folder if present so old 60 MB files don't linger
        val legacyDir = File(context.filesDir, LEGACY_MODEL_STORAGE_DIR)
        if (legacyDir.exists()) {
            runCatching { legacyDir.deleteRecursively() }
        }

        val targetDir = File(context.filesDir, MODEL_STORAGE_DIR)
        val readyMarker = File(targetDir, READY_MARKER_NAME)
        val modelFile = File(targetDir, MODEL_FILE_NAME)
        val vocoderFile = File(targetDir, VOCODER_FILE_NAME)
        val tokensFile = File(targetDir, TOKENS_FILE_NAME)
        val dataDir = File(targetDir, ESPEAK_DIR_NAME)

        if (!readyMarker.exists() ||
            !modelFile.exists() ||
            !vocoderFile.exists() ||
            !tokensFile.exists() ||
            !dataDir.exists()
        ) {
            Log.i(TAG, "Extracting embedded Persian Matcha-TTS voice model (Khadijah)...")
            targetDir.mkdirs()
            copyAssetTree(ASSET_TTS_ROOT, targetDir)
            readyMarker.writeText("ok")
        }

        val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
        val config = OfflineTtsConfig(
            model = OfflineTtsModelConfig(
                matcha = OfflineTtsMatchaModelConfig(
                    acousticModel = modelFile.absolutePath,
                    vocoder = vocoderFile.absolutePath,
                    lexicon = "",
                    tokens = tokensFile.absolutePath,
                    dataDir = dataDir.absolutePath,
                    dictDir = "",
                    noiseScale = 1.0f,
                    lengthScale = 1.0f
                ),
                numThreads = threads,
                debug = false,
                provider = "cpu"
            )
        )

        val engine = OfflineTts(assetManager = null, config = config)
        embeddedTts = engine
        engine
    }

    private fun copyAssetTree(assetPath: String, destDir: File) {
        val assetManager = context.assets
        val children = assetManager.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            destDir.parentFile?.mkdirs()
            assetManager.open(assetPath).use { input ->
                FileOutputStream(destDir).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }
        } else {
            destDir.mkdirs()
            for (child in children) {
                copyAssetTree("$assetPath/$child", File(destDir, child))
            }
        }
    }

    private fun playFloatPcm(samples: FloatArray, sampleRate: Int) {
        // Gentle boost & soft clipping to make speech crisp inside a car cabin
        val pcm16 = ShortArray(samples.size) { i ->
            val scaled = (samples[i] * 1.18f).coerceIn(-1f, 1f)
            (scaled * Short.MAX_VALUE).toInt().toShort()
        }

        stopActiveTrack()

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm16.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        activeTrack = track
        try {
            track.write(pcm16, 0, pcm16.size)
            track.play()
            val durationMs = ((pcm16.size.toDouble() / sampleRate) * 1000.0).toLong() + 180L
            Thread.sleep(durationMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
            if (activeTrack === track) activeTrack = null
        }
    }

    private suspend fun speakWithSystemFallback(
        message: String,
        onNotice: ((String) -> Unit)?
    ) {
        val engine = ensureSystemTtsReady()
        if (engine == null) {
            onNotice?.invoke("خطا در راه‌اندازی موتور صوتی فارسی داخلی")
            return
        }

        val persianLocale = Locale.Builder().setLanguage("fa").setRegion("IR").build()
        val langResult = runCatching { engine.isLanguageAvailable(persianLocale) }
            .getOrDefault(TextToSpeech.LANG_MISSING_DATA)

        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            val genericFa = Locale.Builder().setLanguage("fa").build()
            val genericRes = runCatching { engine.isLanguageAvailable(genericFa) }
                .getOrDefault(TextToSpeech.LANG_MISSING_DATA)
            if (genericRes == TextToSpeech.LANG_MISSING_DATA || genericRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                onNotice?.invoke("موتور صوتی فارسی آماده نشد")
                return
            }
            configureFemaleSystemVoice(engine, genericFa)
        } else {
            configureFemaleSystemVoice(engine, persianLocale)
        }

        withContext(Dispatchers.IO) { playCabinChime() }
        delay(200L)

        runCatching {
            engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "peugeot405_cabin_welcome")
        }
    }

    private suspend fun ensureSystemTtsReady(): TextToSpeech? {
        if (systemTtsReady && systemTts != null) return systemTts
        return suspendCancellableCoroutine { cont ->
            var localTts: TextToSpeech? = null
            localTts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    systemTts = localTts
                    systemTtsReady = true
                    if (cont.isActive) cont.resume(localTts)
                } else {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    private fun configureFemaleSystemVoice(engine: TextToSpeech, targetLocale: Locale) {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        runCatching { engine.setAudioAttributes(attributes) }
        runCatching { engine.language = targetLocale }

        val voices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val persianVoices = voices.filter { it.locale.language.equals("fa", ignoreCase = true) }

        val selectedFemaleVoice: Voice? = persianVoices
            .sortedByDescending { scoreFemaleVoice(it) }
            .firstOrNull { scoreFemaleVoice(it) > 0 }
            ?: persianVoices.firstOrNull()

        var foundExplicitFemale = false
        if (selectedFemaleVoice != null) {
            runCatching {
                engine.voice = selectedFemaleVoice
                foundExplicitFemale = scoreFemaleVoice(selectedFemaleVoice) >= 10
            }
        }

        engine.setSpeechRate(1.08f)
        engine.setPitch(if (foundExplicitFemale) 1.04f else 1.14f)
    }

    private fun scoreFemaleVoice(voice: Voice): Int {
        val name = voice.name.lowercase(Locale.ROOT)
        val features = voice.features?.joinToString(" ")?.lowercase(Locale.ROOT).orEmpty()
        var score = 0
        val explicitlyFemale = name.contains("female") || name.contains("woman") ||
            name.contains("fa-ir-x-fah") || name.contains("fa-ir-x-fae") ||
            name.contains("-f-") || name.endsWith("_f") || features.contains("female")
        val explicitlyMale = (!name.contains("female") && name.contains("male")) ||
            name.contains("man") || name.contains("-m-") || name.endsWith("_m") ||
            (features.contains("male") && !features.contains("female"))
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
            "ساعتِ ${persianNumberToWords(hour)}"
        } else {
            "ساعتِ ${persianNumberToWords(hour)} و ${persianNumberToWords(minute)} دقیقه"
        }

        val weatherText = if (weather.status == WeatherStatus.READY && weather.temperatureC != null) {
            val roundedTemp = weather.temperatureC.roundToInt()
            val tempSpoken = if (roundedTemp < 0) {
                "منفیِ ${persianNumberToWords(-roundedTemp)}"
            } else {
                persianNumberToWords(roundedTemp)
            }
            "وضعیتِ جوی، ${weather.condition.spokenFor(weather.isDay)}، دمای هوا $tempSpoken درجه."
        } else {
            ""
        }

        return buildString {
            // Spaced 'چهارصد و پنج' maps cleanly to espeak-ng's Persian dictionary entry for 'چهارصد'
            append("مسافِرینِ محترمِ خودروی پِژو چهارصد و پنج. ")
            append(timeText)
            append(". ")
            if (weatherText.isNotEmpty()) {
                append(weatherText)
                append(' ')
            }
            append("سفرِ خوبی داشته باشید.")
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
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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

    private fun stopActiveTrack() {
        val track = activeTrack ?: return
        activeTrack = null
        runCatching { track.stop() }
        runCatching { track.release() }
    }

    fun shutdown() {
        stopActiveTrack()
        runCatching { embeddedTts?.release() }
        embeddedTts = null
        runCatching {
            systemTts?.stop()
            systemTts?.shutdown()
        }
        systemTts = null
        systemTtsReady = false
    }

    companion object {
        private const val TAG = "CabinAnnouncement"
        private const val ASSET_TTS_ROOT = "tts"
        private const val LEGACY_MODEL_STORAGE_DIR = "shetab_tts_v1"
        private const val MODEL_STORAGE_DIR = "shetab_tts_v2"
        private const val READY_MARKER_NAME = ".ready_v2"
        private const val MODEL_FILE_NAME = "khadijah_model.onnx"
        private const val VOCODER_FILE_NAME = "vocos-22khz-univ.onnx"
        private const val TOKENS_FILE_NAME = "tokens.txt"
        private const val ESPEAK_DIR_NAME = "espeak-ng-data"
        private const val EMBEDDED_SPEECH_SPEED = 1.15f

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
