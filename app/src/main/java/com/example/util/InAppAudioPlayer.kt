package com.example.util

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class AudioStatus {
    IDLE,
    LOADING,
    PLAYING,
    PAUSED,
    ENDED,
    ERROR
}

data class AudioPlaybackState(
    val activeSongId: String? = null,
    val status: AudioStatus = AudioStatus.IDLE,
    val positionMs: Long = 0L,
    val durationMs: Long = 30_000L,
    val clipLimitMs: Long = 30_000L,
    val errorMessage: String? = null
) {
    val isBusy: Boolean get() = status == AudioStatus.LOADING || status == AudioStatus.PLAYING
}

/**
 * Resolves real 30-second song previews from public iTunes Search / Deezer APIs
 * (no API key or login required) and plays them directly inside the app via MediaPlayer
 * without exposing song title, artist, or cover art.
 */
class InAppAudioPlayer(private val scope: CoroutineScope) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val previewUrlCache = ConcurrentHashMap<String, String>()

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var preparedSongId: String? = null
    private var resolveJob: Job? = null
    private var progressJob: Job? = null
    private var currentClipLimitMs: Long = 30_000L
    private var autoPlayAfterPrepare: Boolean = true

    fun preloadSong(song: Song) {
        if (previewUrlCache.containsKey(song.id)) return
        scope.launch {
            resolvePreviewUrl(song)
        }
    }

    fun playOrToggle(song: Song, clipLimitSeconds: Int? = null) {
        val current = _state.value
        val limitMs = (clipLimitSeconds ?: 30).coerceIn(3, 30) * 1000L
        currentClipLimitMs = limitMs

        // If the same song is already prepared, just toggle play/pause/replay
        if (preparedSongId == song.id && mediaPlayer != null) {
            when (current.status) {
                AudioStatus.PLAYING -> pause()
                AudioStatus.PAUSED -> {
                    val pos = current.positionMs
                    if (pos >= limitMs - 200L) {
                        seekAndResume(0, limitMs)
                    } else {
                        resume(limitMs)
                    }
                }
                AudioStatus.ENDED -> seekAndResume(0, limitMs)
                AudioStatus.LOADING -> Unit
                else -> startFetchingAndPlaying(song, limitMs)
            }
            return
        }

        // If currently loading this exact song, ignore duplicate taps
        if (current.activeSongId == song.id && current.status == AudioStatus.LOADING) {
            return
        }

        startFetchingAndPlaying(song, limitMs)
    }

    fun replay(song: Song, clipLimitSeconds: Int? = null) {
        val limitMs = (clipLimitSeconds ?: 30).coerceIn(3, 30) * 1000L
        currentClipLimitMs = limitMs
        if (preparedSongId == song.id && mediaPlayer != null) {
            seekAndResume(0, limitMs)
        } else {
            startFetchingAndPlaying(song, limitMs)
        }
    }

    fun updateClipLimit(clipLimitSeconds: Int) {
        val limitMs = clipLimitSeconds.coerceIn(3, 30) * 1000L
        currentClipLimitMs = limitMs
        _state.update { it.copy(clipLimitMs = limitMs) }
        val mp = mediaPlayer
        if (_state.value.status == AudioStatus.PLAYING && mp != null) {
            val pos = safeCurrentPosition(mp).toLong()
            if (pos >= limitMs) {
                stopAtClipLimit(mp)
            }
        }
    }

    fun pause() {
        stopProgressLoop()
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
        } catch (_: Exception) {
        }
        _state.update {
            if (it.status == AudioStatus.PLAYING) {
                it.copy(status = AudioStatus.PAUSED)
            } else {
                it
            }
        }
    }

    fun stop() {
        resolveJob?.cancel()
        resolveJob = null
        stopProgressLoop()
        releasePlayer()
        preparedSongId = null
        _state.value = AudioPlaybackState(clipLimitMs = currentClipLimitMs)
    }

    fun release() {
        stop()
    }

    private fun startFetchingAndPlaying(song: Song, limitMs: Long) {
        resolveJob?.cancel()
        stopProgressLoop()
        releasePlayer()
        preparedSongId = null
        autoPlayAfterPrepare = true

        _state.value = AudioPlaybackState(
            activeSongId = song.id,
            status = AudioStatus.LOADING,
            positionMs = 0L,
            durationMs = 30_000L,
            clipLimitMs = limitMs,
            errorMessage = null
        )

        resolveJob = scope.launch {
            val previewUrl = resolvePreviewUrl(song)
            if (previewUrl.isNullOrBlank()) {
                _state.update {
                    if (it.activeSongId == song.id) {
                        it.copy(
                            status = AudioStatus.ERROR,
                            errorMessage = "Ehhez a dalhoz nem található belső előnézet."
                        )
                    } else it
                }
                return@launch
            }

            prepareAndPlay(song.id, previewUrl, limitMs)
        }
    }

    private fun prepareAndPlay(songId: String, url: String, limitMs: Long) {
        releasePlayer()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (_state.value.activeSongId != songId) {
                        player.release()
                        return@setOnPreparedListener
                    }
                    preparedSongId = songId
                    val actualDur = player.duration.toLong().takeIf { it > 0L } ?: 30_000L
                    _state.update {
                        it.copy(
                            durationMs = actualDur,
                            clipLimitMs = minOf(limitMs, actualDur),
                            errorMessage = null
                        )
                    }
                    if (autoPlayAfterPrepare) {
                        player.start()
                        _state.update { it.copy(status = AudioStatus.PLAYING, positionMs = 0L) }
                        startProgressLoop(player)
                    } else {
                        _state.update { it.copy(status = AudioStatus.PAUSED, positionMs = 0L) }
                    }
                }
                setOnCompletionListener {
                    stopProgressLoop()
                    _state.update {
                        if (it.activeSongId == songId) {
                            it.copy(status = AudioStatus.ENDED, positionMs = it.durationMs)
                        } else it
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopProgressLoop()
                    _state.update {
                        if (it.activeSongId == songId) {
                            it.copy(
                                status = AudioStatus.ERROR,
                                errorMessage = "Hiba a lejátszáskor. Ellenőrizd az internetkapcsolatot!"
                            )
                        } else it
                    }
                    true
                }
            }
            mediaPlayer = mp
            mp.prepareAsync()
        } catch (_: Exception) {
            _state.update {
                if (it.activeSongId == songId) {
                    it.copy(
                        status = AudioStatus.ERROR,
                        errorMessage = "Nem sikerült elindítani a hangrészletet."
                    )
                } else it
            }
        }
    }

    private fun resume(limitMs: Long) {
        val mp = mediaPlayer ?: return
        try {
            currentClipLimitMs = limitMs
            mp.start()
            _state.update { it.copy(status = AudioStatus.PLAYING, clipLimitMs = limitMs) }
            startProgressLoop(mp)
        } catch (_: Exception) {
        }
    }

    private fun seekAndResume(positionMs: Int, limitMs: Long) {
        val mp = mediaPlayer ?: return
        try {
            currentClipLimitMs = limitMs
            mp.seekTo(positionMs)
            mp.start()
            _state.update {
                it.copy(
                    status = AudioStatus.PLAYING,
                    positionMs = positionMs.toLong(),
                    clipLimitMs = limitMs
                )
            }
            startProgressLoop(mp)
        } catch (_: Exception) {
        }
    }

    private fun startProgressLoop(mp: MediaPlayer) {
        stopProgressLoop()
        progressJob = scope.launch {
            while (true) {
                val active = try {
                    mp.isPlaying
                } catch (_: Exception) {
                    false
                }
                if (!active) break

                val pos = safeCurrentPosition(mp).toLong()
                val effectiveLimit = minOf(currentClipLimitMs, _state.value.durationMs)
                if (pos >= effectiveLimit) {
                    stopAtClipLimit(mp)
                    break
                }
                _state.update { it.copy(positionMs = pos) }
                delay(120L)
            }
        }
    }

    private fun stopAtClipLimit(mp: MediaPlayer) {
        stopProgressLoop()
        try {
            if (mp.isPlaying) {
                mp.pause()
            }
            mp.seekTo(0)
        } catch (_: Exception) {
        }
        _state.update {
            it.copy(
                status = AudioStatus.ENDED,
                positionMs = minOf(currentClipLimitMs, it.durationMs)
            )
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.let {
                try {
                    if (it.isPlaying) it.stop()
                } catch (_: Exception) {
                }
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    private fun safeCurrentPosition(mp: MediaPlayer): Int {
        return try {
            mp.currentPosition
        } catch (_: Exception) {
            0
        }
    }

    private suspend fun resolvePreviewUrl(song: Song): String? = withContext(Dispatchers.IO) {
        previewUrlCache[song.id]?.let { return@withContext it }

        val query = "${song.artist} ${song.title}"
        val itunesHu = fetchFromItunes(query, song, country = "HU")
        if (itunesHu != null) {
            previewUrlCache[song.id] = itunesHu
            return@withContext itunesHu
        }

        val itunesUs = fetchFromItunes(query, song, country = "US")
        if (itunesUs != null) {
            previewUrlCache[song.id] = itunesUs
            return@withContext itunesUs
        }

        val deezer = fetchFromDeezer(query, song)
        if (deezer != null) {
            previewUrlCache[song.id] = deezer
            return@withContext deezer
        }

        null
    }

    private fun fetchFromItunes(query: String, song: Song, country: String): String? {
        return runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&entity=song&limit=6&country=$country"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val results = JSONObject(body).optJSONArray("results") ?: return@use null
                var bestUrl: String? = null
                var bestScore = -1
                val targetTitle = normalizeText(song.title)
                val targetArtist = normalizeText(song.artist)

                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val preview = item.optString("previewUrl", "")
                    if (preview.isBlank() || !preview.startsWith("http")) continue
                    val trackName = normalizeText(item.optString("trackName", ""))
                    val artistName = normalizeText(item.optString("artistName", ""))
                    val score = scoreMatch(targetTitle, targetArtist, trackName, artistName)
                    if (score > bestScore) {
                        bestScore = score
                        bestUrl = preview
                    }
                }
                bestUrl
            }
        }.getOrNull()
    }

    private fun fetchFromDeezer(query: String, song: Song): String? {
        return runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://api.deezer.com/search?q=$encoded&limit=6"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val results = JSONObject(body).optJSONArray("data") ?: return@use null
                var bestUrl: String? = null
                var bestScore = -1
                val targetTitle = normalizeText(song.title)
                val targetArtist = normalizeText(song.artist)

                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val preview = item.optString("preview", "")
                    if (preview.isBlank() || !preview.startsWith("http")) continue
                    val trackName = normalizeText(item.optString("title", ""))
                    val artistObj = item.optJSONObject("artist")
                    val artistName = normalizeText(artistObj?.optString("name", "") ?: "")
                    val score = scoreMatch(targetTitle, targetArtist, trackName, artistName)
                    if (score > bestScore) {
                        bestScore = score
                        bestUrl = preview
                    }
                }
                bestUrl
            }
        }.getOrNull()
    }

    private fun scoreMatch(
        targetTitle: String,
        targetArtist: String,
        candidateTitle: String,
        candidateArtist: String
    ): Int {
        var score = 0
        if (candidateTitle == targetTitle) score += 10
        else if (candidateTitle.contains(targetTitle) || targetTitle.contains(candidateTitle)) score += 6

        val artistTokens = targetArtist.split(" ").filter { it.length >= 2 }
        if (artistTokens.isNotEmpty() && artistTokens.any { candidateArtist.contains(it) }) {
            score += 6
        }
        // Prefer studio originals over live/remix/karaoke covers
        if (candidateTitle.contains("karaoke") || candidateTitle.contains("cover") || candidateTitle.contains("tribute")) {
            score -= 8
        }
        if (candidateTitle.contains("live")) score -= 3
        if (candidateTitle.contains("remix")) score -= 4
        return score
    }

    private fun normalizeText(value: String): String {
        val decomposed = Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z0-9 ]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
