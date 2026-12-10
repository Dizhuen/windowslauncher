package rocks.gorjan.gokixp.agent

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.*
import rocks.gorjan.gokixp.MainActivity
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

enum class TtsEngine(
    val id: String,
    val label: String,
    val voicePref: String,
    val credit: String
) {
    ANDROID_TTS("android_tts", "Системный TTS (Русский / RHVoice)", "agent_tts_voice_android", "озвучка: системный TTS"),
    GOOGLE_TTS("google_tts", "Google TTS (Онлайн, Русский)", "agent_tts_voice_google", "озвучка: Google TTS"),
    SAPI4("sapi4", "SAPI4 (tetyys.com, Английский)", "agent_tts_voice_sapi4", "voice by tetyys.com");

    companion object {
        val DEFAULT = ANDROID_TTS
        fun fromId(id: String?): TtsEngine = entries.find { it.id == id } ?: DEFAULT
    }
}

data class VoiceOption(val id: String, val label: String)

object TtsSettings {
    const val KEY_ENGINE = "agent_tts_engine"

    private fun prefs(context: Context) =
        context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)

    fun engine(context: Context): TtsEngine =
        TtsEngine.fromId(prefs(context).getString(KEY_ENGINE, TtsEngine.DEFAULT.id))

    fun setEngine(context: Context, engine: TtsEngine) {
        prefs(context).edit().putString(KEY_ENGINE, engine.id).apply()
    }

    fun voice(context: Context, engine: TtsEngine): String =
        prefs(context).getString(engine.voicePref, "")?.trim() ?: ""

    fun setVoice(context: Context, engine: TtsEngine, voiceId: String) {
        prefs(context).edit().putString(engine.voicePref, voiceId.trim()).apply()
    }

    val googleVoices: List<VoiceOption> = listOf(
        VoiceOption("ru", "Русский (стандарт)"),
        VoiceOption("ru_slow", "Русский (спокойный)"),
        VoiceOption("en", "Английский (US)")
    )

    val sapi4Voices: List<VoiceOption> = listOf(
        VoiceOption("", "По умолчанию (голос персонажа)"),
        VoiceOption("Sam", "Microsoft Sam"),
        VoiceOption("Mike", "Microsoft Mike"),
        VoiceOption("Mary", "Microsoft Mary"),
        VoiceOption("Adult Male #2, American English (TruVoice)", "Bonzi / Adult Male #2"),
        VoiceOption("Adult Female #2, American English (TruVoice)", "Adult Female #2"),
        VoiceOption("RoboSoft One", "RoboSoft One"),
        VoiceOption("RoboSoft Two", "RoboSoft Two"),
        VoiceOption("Whispery", "Whispery")
    )

    fun loadAndroidVoices(context: Context, onLoaded: (List<VoiceOption>) -> Unit) {
        val appCtx = context.applicationContext
        val mainHandler = Handler(Looper.getMainLooper())
        var ttsRef: TextToSpeech? = null
        ttsRef = TextToSpeech(appCtx) { status ->
            val result = mutableListOf(VoiceOption("", "Авто (русский по умолчанию)"))
            try {
                if (status == TextToSpeech.SUCCESS) {
                    val sorted = ttsRef?.voices.orEmpty().sortedWith(
                        compareBy<android.speech.tts.Voice>(
                            { if (it.locale?.language == "ru") 0 else 1 },
                            { if (!it.isNetworkConnectionRequired) 0 else 1 },
                            { it.name }
                        )
                    )
                    for (v in sorted) {
                        val lang = v.locale?.displayLanguage?.replaceFirstChar { it.uppercase() }
                            ?: v.locale?.toLanguageTag().orEmpty()
                        val tag = if (v.isNetworkConnectionRequired) "онлайн" else "оффлайн"
                        val shortName = v.name.removePrefix("ru-ru-x-").removePrefix("ru-RU-")
                        result.add(VoiceOption(v.name, "$lang — $shortName ($tag)"))
                    }
                }
            } catch (e: Exception) {
                Log.w("TtsSettings", "Failed to list Android TTS voices", e)
            } finally {
                try { ttsRef?.shutdown() } catch (_: Exception) {}
            }
            mainHandler.post { onLoaded(result) }
        }
    }
}

class TTSService(private val context: Context) {

    private var currentMediaPlayer: MediaPlayer? = null
    private val ttsCache = File(context.cacheDir, "tts_cache")

    private val MAX_CACHE_SIZE_MB = 50
    private val MAX_CACHE_FILES = 100
    private val MAX_CACHE_SIZE_BYTES = MAX_CACHE_SIZE_MB * 1024L * 1024L

    init {
        if (!ttsCache.exists()) ttsCache.mkdirs()
        CoroutineScope(Dispatchers.IO).launch { manageCacheSize() }
    }

    fun speakText(
        text: String,
        agent: Agent,
        onStart: () -> Unit,
        onAudioReady: (audioDurationMs: Long) -> Unit,
        onComplete: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        stopCurrentAudio()
        onStart()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val audioFile = fetchOrGetCachedAudio(text, agent)
                withContext(Dispatchers.Main) {
                    playAudioFile(audioFile, onAudioReady, onComplete, onError)
                }
            } catch (e: Exception) {
                Log.e("TTSService", "Error in TTS process", e)
                withContext(Dispatchers.Main) { onError(e) }
            }
        }
    }

    private suspend fun fetchOrGetCachedAudio(text: String, agent: Agent): File {
        val engine = TtsSettings.engine(context)
        val selectedVoice = TtsSettings.voice(context, engine)
        val ext = if (engine == TtsEngine.GOOGLE_TTS) "mp3" else "wav"
        val cacheKey = createCacheKey(text, agent, engine, selectedVoice)
        val cachedFile = File(ttsCache, "$cacheKey.$ext")

        if (cachedFile.exists() && cachedFile.length() > 0) return cachedFile

        when (engine) {
            TtsEngine.ANDROID_TTS -> {
                try {
                    synthesizeWithAndroidTts(text, agent, selectedVoice, cachedFile)
                } catch (e: Exception) {
                    Log.w("TTSService", "Android TTS failed, falling back to Google TTS", e)
                    val fallbackFile = File(ttsCache, "${cacheKey}_fallback.mp3")
                    downloadGoogleTts(text, "ru", fallbackFile)
                    return fallbackFile
                }
            }
            TtsEngine.GOOGLE_TTS -> downloadGoogleTts(text, selectedVoice.ifEmpty { "ru" }, cachedFile)
            TtsEngine.SAPI4 -> downloadSapi4(text, agent, selectedVoice, cachedFile)
        }

        CoroutineScope(Dispatchers.IO).launch { manageCacheSize() }
        return cachedFile
    }

    private suspend fun synthesizeWithAndroidTts(text: String, agent: Agent, selectedVoice: String, outFile: File) {
        val initDeferred = CompletableDeferred<Boolean>()
        var tts: TextToSpeech? = null
        withContext(Dispatchers.Main) {
            tts = TextToSpeech(context.applicationContext) { status ->
                initDeferred.complete(status == TextToSpeech.SUCCESS)
            }
        }
        try {
            val ok = withTimeoutOrNull(4000L) { initDeferred.await() } ?: false
            val engine = tts ?: throw Exception("Android TTS unavailable")
            if (!ok) throw Exception("Android TTS init failed")

            var voiceApplied = false
            if (selectedVoice.isNotEmpty()) {
                val match = engine.voices?.find { it.name == selectedVoice }
                if (match != null) {
                    engine.voice = match
                    voiceApplied = true
                }
            }
            if (!voiceApplied) {
                val bestRu = engine.voices
                    ?.filter { it.locale?.language == "ru" }
                    ?.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }
                    ?.firstOrNull()
                if (bestRu != null) engine.voice = bestRu else engine.language = Locale("ru", "RU")
            }

            val pitchFactor = (agent.pitch / 100.0f).coerceIn(0.8f, 1.25f)
            engine.setPitch(if (selectedVoice.isEmpty()) pitchFactor else 1.0f)
            engine.setSpeechRate(1.0f)

            val doneDeferred = CompletableDeferred<Boolean>()
            val utteranceId = "agent_${System.currentTimeMillis()}"
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) { if (id == utteranceId) doneDeferred.complete(true) }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) { if (id == utteranceId) doneDeferred.complete(false) }
                override fun onError(id: String?, errorCode: Int) { if (id == utteranceId) doneDeferred.complete(false) }
            })

            if (engine.synthesizeToFile(text, Bundle(), outFile, utteranceId) != TextToSpeech.SUCCESS) {
                throw Exception("synthesizeToFile failed")
            }
            val finished = withTimeoutOrNull(15000L) { doneDeferred.await() } ?: false
            if (!finished || !outFile.exists() || outFile.length() == 0L) {
                outFile.delete()
                throw Exception("Android TTS produced empty audio")
            }
        } finally {
            try { tts?.shutdown() } catch (_: Exception) {}
        }
    }

    private fun downloadGoogleTts(text: String, voiceId: String, outFile: File) {
        val lang = if (voiceId == "en") "en" else "ru"
        val chunks = splitForGoogleTts(text, 180)
        FileOutputStream(outFile).use { output ->
            for (chunk in chunks) {
                val builder = Uri.Builder()
                    .scheme("https")
                    .authority("translate.google.com")
                    .path("translate_tts")
                    .appendQueryParameter("ie", "UTF-8")
                    .appendQueryParameter("tl", lang)
                    .appendQueryParameter("client", "tw-ob")
                    .appendQueryParameter("q", chunk)
                if (voiceId == "ru_slow") builder.appendQueryParameter("ttsspeed", "0.24")
                val conn = (URL(builder.build().toString()).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)")
                }
                try {
                    if (conn.responseCode !in 200..299) throw Exception("Google TTS HTTP ${conn.responseCode}")
                    conn.inputStream.use { input -> input.copyTo(output) }
                } finally {
                    conn.disconnect()
                }
            }
        }
        if (!outFile.exists() || outFile.length() == 0L) {
            outFile.delete()
            throw Exception("Google TTS returned empty audio")
        }
    }

    private fun splitForGoogleTts(text: String, maxLen: Int): List<String> {
        val clean = text.trim().replace(Regex("\\s+"), " ")
        if (clean.length <= maxLen) return listOf(clean)
        val result = mutableListOf<String>()
        var remaining = clean
        while (remaining.length > maxLen) {
            var cut = remaining.lastIndexOfAny(charArrayOf('.', '!', '?', ';', ','), maxLen)
            if (cut < maxLen / 3) cut = remaining.lastIndexOf(' ', maxLen)
            if (cut <= 0) cut = maxLen
            result.add(remaining.substring(0, cut + 1).trim())
            remaining = remaining.substring(cut + 1).trim()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
    }

    private fun downloadSapi4(text: String, agent: Agent, selectedVoice: String, outFile: File) {
        val voice = selectedVoice.ifEmpty { agent.voiceName }
        val urlStr = Uri.Builder()
            .scheme("https")
            .authority("www.tetyys.com")
            .appendPath("SAPI4")
            .appendPath("SAPI4")
            .appendQueryParameter("text", text)
            .appendQueryParameter("voice", voice)
            .appendQueryParameter("pitch", agent.pitch.toString())
            .appendQueryParameter("speed", agent.speed.toString())
            .build()
            .toString()
        val connection = URL(urlStr).openConnection()
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        connection.inputStream.use { input -> FileOutputStream(outFile).use { output -> input.copyTo(output) } }
    }

    private fun createCacheKey(text: String, agent: Agent, engine: TtsEngine, voice: String): String {
        val input = "engine=${engine.id}&voice=$voice&text=${text.trim()}&pitch=${agent.pitch}&speed=${agent.speed}&agent=${agent.id}"
        val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun playAudioFile(
        audioFile: File,
        onAudioReady: (audioDurationMs: Long) -> Unit,
        onComplete: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            currentMediaPlayer = MediaPlayer().apply {
                setDataSource(audioFile.absolutePath)
                setOnPreparedListener { mp -> onAudioReady(mp.duration.toLong()); mp.start() }
                setOnCompletionListener { mp -> mp.release(); currentMediaPlayer = null; onComplete() }
                setOnErrorListener { mp, what, extra ->
                    mp.release(); currentMediaPlayer = null
                    onError(Exception("MediaPlayer error: what=$what, extra=$extra")); true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            onError(e)
        }
    }

    fun stopCurrentAudio() {
        currentMediaPlayer?.let { player ->
            try { if (player.isPlaying) player.stop(); player.release() } catch (_: Exception) {}
            finally { currentMediaPlayer = null }
        }
    }

    private fun manageCacheSize() {
        try {
            val files = ttsCache.listFiles() ?: return
            val (fileCount, totalSize) = getCacheStats()
            if (fileCount > MAX_CACHE_FILES || totalSize > MAX_CACHE_SIZE_BYTES) {
                var deletedFiles = 0; var freedBytes = 0L
                for (file in files.sortedBy { it.lastModified() }) {
                    if (fileCount - deletedFiles <= MAX_CACHE_FILES * 0.8 && totalSize - freedBytes <= MAX_CACHE_SIZE_BYTES * 0.8) break
                    val size = file.length()
                    if (file.delete()) { deletedFiles++; freedBytes += size }
                }
            }
        } catch (_: Exception) {}
    }

    private fun getCacheStats(): Pair<Int, Long> = try {
        val files = ttsCache.listFiles() ?: return Pair(0, 0L)
        Pair(files.size, files.sumOf { it.length() })
    } catch (_: Exception) { Pair(0, 0L) }

    fun cleanup() {
        stopCurrentAudio()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
                ttsCache.listFiles()?.forEach { if (it.lastModified() < oneWeekAgo) it.delete() }
            } catch (_: Exception) {}
        }
    }
}
import kotlinx.coroutines.*
import rocks.gorjan.gokixp.agent.Agent
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

class TTSService(private val context: Context) {
    
    private var currentMediaPlayer: MediaPlayer? = null
    private val ttsCache = File(context.cacheDir, "tts_cache")
    
    // Cache management constants
    private val MAX_CACHE_SIZE_MB = 50 // Maximum 50MB cache
    private val MAX_CACHE_FILES = 100 // Maximum 100 cached files
    private val MAX_CACHE_SIZE_BYTES = MAX_CACHE_SIZE_MB * 1024L * 1024L
    
    init {
        if (!ttsCache.exists()) {
            ttsCache.mkdirs()
        }
        
        // Initialize cache cleanup on startup
        CoroutineScope(Dispatchers.IO).launch {
            manageCacheSize()
        }
    }
    
    fun speakText(
        text: String,
        agent: Agent,
        onStart: () -> Unit,
        onAudioReady: (audioDurationMs: Long) -> Unit,
        onComplete: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        // Stop any currently playing audio
        stopCurrentAudio()
        
        // Signal that TTS process started
        onStart()
        
        // Start TTS process in background
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val audioFile = fetchOrGetCachedAudio(text, agent)
                
                withContext(Dispatchers.Main) {
                    playAudioFile(audioFile, onAudioReady, onComplete, onError)
                }
                
            } catch (e: Exception) {
                Log.e("TTSService", "Error in TTS process", e)
                withContext(Dispatchers.Main) {
                    onError(e)
                }
            }
        }
    }
    
    private suspend fun fetchOrGetCachedAudio(text: String, agent: Agent): File {
        // Create cache key based on text and agent voice parameters
        val cacheKey = createCacheKey(text, agent)
        val cachedFile = File(ttsCache, "$cacheKey.wav")
        
        if (cachedFile.exists() && cachedFile.length() > 0) {
            Log.d("TTSService", "✓ CACHE HIT - Using cached audio for: \"$text\" (${cachedFile.length()} bytes)")
            Log.d("TTSService", "Cache key: $cacheKey")
            return cachedFile
        }
        
        Log.d("TTSService", "✗ CACHE MISS - Fetching new audio for: \"$text\"")
        Log.d("TTSService", "Cache key: $cacheKey")
        
        // Build SAPI4 URL
        val encodedText = URLEncoder.encode(text, "UTF-8")
        val encodedVoice = URLEncoder.encode(agent.voiceName, "UTF-8")
        val url = "https://www.tetyys.com/SAPI4/SAPI4?text=$encodedText&voice=$encodedVoice&pitch=${agent.pitch}&speed=${agent.speed}"
        
        Log.d("TTSService", "Fetching TTS audio from: $url")
        
        // Download and cache the audio file
        val connection = URL(url).openConnection()
        connection.connectTimeout = 10000 // 10 seconds
        connection.readTimeout = 30000 // 30 seconds
        
        connection.inputStream.use { input ->
            FileOutputStream(cachedFile).use { output ->
                input.copyTo(output)
            }
        }
        
        val cacheStats = getCacheStats()
        Log.d("TTSService", "✓ Audio cached successfully for: \"$text\" (${cachedFile.length()} bytes)")
        Log.d("TTSService", "Cache stats: ${cacheStats.first} files, ${formatBytes(cacheStats.second)} total")
        
        // Manage cache size after adding new file
        CoroutineScope(Dispatchers.IO).launch {
            manageCacheSize()
        }
        
        return cachedFile
    }
    
    private fun createCacheKey(text: String, agent: Agent): String {
        // Normalize text to ensure consistent caching (trim, lowercase for cache key generation)
        val normalizedText = text.trim()
        
        // Create a comprehensive input string that includes all voice parameters
        val input = buildString {
            append("text=").append(normalizedText)
            append("&voice=").append(agent.voiceName)
            append("&pitch=").append(agent.pitch)
            append("&speed=").append(agent.speed)
            append("&agent=").append(agent.id) // Include agent ID for additional uniqueness
        }
        
        Log.d("TTSService", "Cache key input: $input")
        
        // Generate MD5 hash for cache key
        val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
    
    private fun playAudioFile(
        audioFile: File,
        onAudioReady: (audioDurationMs: Long) -> Unit,
        onComplete: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            currentMediaPlayer = MediaPlayer().apply {
                setDataSource(audioFile.absolutePath)
                
                setOnPreparedListener { mediaPlayer ->
                    val audioDuration = mediaPlayer.duration.toLong()
                    Log.d("TTSService", "Audio prepared, duration: ${audioDuration}ms, starting playback")
                    onAudioReady(audioDuration)
                    mediaPlayer.start()
                }
                
                setOnCompletionListener { mediaPlayer ->
                    Log.d("TTSService", "Audio playback completed")
                    mediaPlayer.release()
                    currentMediaPlayer = null
                    onComplete()
                }
                
                setOnErrorListener { mediaPlayer, what, extra ->
                    Log.e("TTSService", "MediaPlayer error: what=$what, extra=$extra")
                    mediaPlayer.release()
                    currentMediaPlayer = null
                    onError(Exception("MediaPlayer error: what=$what, extra=$extra"))
                    true
                }
                
                prepareAsync()
            }
            
        } catch (e: Exception) {
            Log.e("TTSService", "Error setting up MediaPlayer", e)
            onError(e)
        }
    }
    
    fun stopCurrentAudio() {
        currentMediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            } catch (e: Exception) {
                Log.w("TTSService", "Error stopping MediaPlayer", e)
            } finally {
                currentMediaPlayer = null
            }
        }
    }
    
    private fun manageCacheSize() {
        try {
            val files = ttsCache.listFiles() ?: return
            val (fileCount, totalSize) = getCacheStats()
            
            Log.d("TTSService", "Cache management: $fileCount files, ${formatBytes(totalSize)}")
            
            // Check if cache cleanup is needed
            if (fileCount > MAX_CACHE_FILES || totalSize > MAX_CACHE_SIZE_BYTES) {
                Log.d("TTSService", "Cache cleanup needed - files: $fileCount/$MAX_CACHE_FILES, size: ${formatBytes(totalSize)}/${formatBytes(MAX_CACHE_SIZE_BYTES)}")
                
                // Sort files by last accessed time (oldest first)
                val sortedFiles = files.sortedBy { it.lastModified() }
                
                var deletedFiles = 0
                var freedBytes = 0L
                
                // Delete oldest files until we're under limits
                for (file in sortedFiles) {
                    if (fileCount - deletedFiles <= MAX_CACHE_FILES * 0.8 && 
                        totalSize - freedBytes <= MAX_CACHE_SIZE_BYTES * 0.8) {
                        break // Keep 80% of limits to avoid frequent cleanups
                    }
                    
                    val fileSize = file.length()
                    if (file.delete()) {
                        deletedFiles++
                        freedBytes += fileSize
                        Log.d("TTSService", "Deleted cached file: ${file.name} (${formatBytes(fileSize)})")
                    }
                }
                
                Log.d("TTSService", "Cache cleanup complete: deleted $deletedFiles files, freed ${formatBytes(freedBytes)}")
            }
            
        } catch (e: Exception) {
            Log.w("TTSService", "Error managing cache size", e)
        }
    }
    
    private fun getCacheStats(): Pair<Int, Long> {
        return try {
            val files = ttsCache.listFiles() ?: return Pair(0, 0L)
            val fileCount = files.size
            val totalSize = files.sumOf { it.length() }
            Pair(fileCount, totalSize)
        } catch (e: Exception) {
            Log.w("TTSService", "Error getting cache stats", e)
            Pair(0, 0L)
        }
    }
    
    private fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
            bytes >= 1024 -> "%.1f KB".format(bytes / 1024.0)
            else -> "$bytes bytes"
        }
    }
    
    fun cleanup() {
        stopCurrentAudio()
        // Clean up old cache files (older than 7 days)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
                ttsCache.listFiles()?.forEach { file ->
                    if (file.lastModified() < oneWeekAgo) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                Log.w("TTSService", "Error cleaning up cache", e)
            }
        }
    }
}
