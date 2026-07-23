package com.example.audio

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.R
import com.example.data.DevotionalDataStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object MediaPlayerManager {
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentTrackTitle = MutableStateFlow("Ganesh Mool Mantra")
    val currentTrackTitle: StateFlow<String> = _currentTrackTitle

    private val _currentTrackId = MutableStateFlow("mantra_mool")
    val currentTrackId: StateFlow<String> = _currentTrackId

    private val _currentProgress = MutableStateFlow(0f)
    val currentProgress: StateFlow<Float> = _currentProgress

    private val _currentTimeText = MutableStateFlow("00:00")
    val currentTimeText: StateFlow<String> = _currentTimeText

    private val _durationText = MutableStateFlow("05:00")
    val durationText: StateFlow<String> = _durationText

    private val _isLooping = MutableStateFlow(false)
    val isLooping: StateFlow<Boolean> = _isLooping

    private val _sleepTimerMinutes = MutableStateFlow<Int?>(null)
    val sleepTimerMinutes: StateFlow<Int?> = _sleepTimerMinutes

    private var exoPlayer: ExoPlayer? = null
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null
    private var progressUpdaterJob: Job? = null

    private var currentPositionMs = 0L
    private val totalDurationMs = 300000L // 5 minutes

    init {
        startProgressUpdater()
    }

    fun getExoPlayer(): ExoPlayer? = exoPlayer

    fun initPlayer(context: Context) {
        if (exoPlayer == null) {
            val appContext = context.applicationContext
            exoPlayer = ExoPlayer.Builder(appContext).build().apply {
                repeatMode = Player.REPEAT_MODE_ONE
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        _isPlaying.value = playing
                        if (playing) {
                            startSynthDrone()
                            startProgressUpdater()
                        } else {
                            stopSynthDrone()
                            progressUpdaterJob?.cancel()
                        }
                    }

                    override fun onPositionDiscontinuity(
                        oldPosition: Player.PositionInfo,
                        newPosition: Player.PositionInfo,
                        reason: Int
                    ) {
                        currentPositionMs = newPosition.positionMs
                    }
                })
            }
        }
    }

    fun play(context: Context, trackTitle: String) {
        _currentTrackTitle.value = trackTitle
        initPlayer(context)
        val player = exoPlayer ?: return

        scope.launch {
            val file = createSilenceWavFile(context)
            val dataStore = DevotionalDataStore(context)
            val deityId = dataStore.selectedDeity.first()

            val deityImageResId = when (deityId) {
                "shiva" -> R.drawable.img_shiva
                "sai_baba" -> R.drawable.img_sai_baba
                "swami_samarth" -> R.drawable.img_swami_samarth
                "lakshmi" -> R.drawable.img_lakshmi
                "hanuman" -> R.drawable.img_hanuman
                else -> R.drawable.img_hero_banner
            }

            withContext(Dispatchers.Main) {
                val artworkUri = Uri.parse("android.resource://${context.packageName}/$deityImageResId")
                val mediaMetadata = MediaMetadata.Builder()
                    .setTitle(trackTitle)
                    .setArtist("Shree Ganesh Devotion")
                    .setArtworkUri(artworkUri)
                    .build()

                val mediaItem = MediaItem.Builder()
                    .setUri(Uri.fromFile(file))
                    .setMediaMetadata(mediaMetadata)
                    .build()

                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
                _isPlaying.value = true
            }
        }
    }

    fun playTrack(context: Context, trackId: String, trackTitle: String) {
        _currentTrackId.value = trackId
        play(context, trackTitle)
    }

    fun togglePlayPause(context: Context, trackTitle: String = _currentTrackTitle.value) {
        if (_isPlaying.value) {
            pause()
        } else {
            val player = exoPlayer
            if (player != null && player.playbackState == Player.STATE_READY) {
                player.play()
                _isPlaying.value = true
            } else {
                play(context, trackTitle)
            }
        }
    }

    fun pause() {
        exoPlayer?.pause()
        _isPlaying.value = false
    }

    fun seekTo(progress: Float) {
        val position = (progress.coerceIn(0f, 1f) * totalDurationMs).toLong()
        exoPlayer?.seekTo(position)
        currentPositionMs = position
        _currentProgress.value = progress.coerceIn(0f, 1f)
        updateTimeTexts()
    }

    fun seekByOffset(offsetMs: Long) {
        val newPos = (currentPositionMs + offsetMs).coerceIn(0L, totalDurationMs)
        exoPlayer?.seekTo(newPos)
        currentPositionMs = newPos
        _currentProgress.value = currentPositionMs.toFloat() / totalDurationMs
        updateTimeTexts()
    }

    fun toggleLoop() {
        _isLooping.value = !_isLooping.value
        exoPlayer?.repeatMode = if (_isLooping.value) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    fun setSleepTimer(minutes: Int?) {
        _sleepTimerMinutes.value = minutes
        timerJob?.cancel()
        if (minutes != null && minutes > 0) {
            timerJob = scope.launch {
                var remainingSeconds = minutes * 60
                while (remainingSeconds > 0) {
                    delay(1000)
                    remainingSeconds--
                    _sleepTimerMinutes.value = (remainingSeconds + 59) / 60
                }
                withContext(Dispatchers.Main) {
                    pause()
                    _sleepTimerMinutes.value = null
                }
            }
        }
    }

    private fun startProgressUpdater() {
        progressUpdaterJob?.cancel()
        progressUpdaterJob = scope.launch {
            while (isActive) {
                if (_isPlaying.value) {
                    withContext(Dispatchers.Main) {
                        currentPositionMs = exoPlayer?.currentPosition ?: 0L
                    }
                    _currentProgress.value = currentPositionMs.toFloat() / totalDurationMs
                    updateTimeTexts()
                }
                delay(1000)
            }
        }
    }

    private fun updateTimeTexts() {
        _currentTimeText.value = formatTime(currentPositionMs)
        _durationText.value = formatTime(totalDurationMs)
    }

    private fun formatTime(millis: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun startSynthDrone() {
        stopSynthDrone()
        synthJob = scope.launch {
            val sampleRate = 44100
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = minBufferSize * 2

            val track = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
                AudioTrack.MODE_STREAM
            )

            audioTrack = track
            track.play()

            val f0 = 136.10 // Cosmic Om frequency
            val f1 = f0 * 1.5 // Fifth harmonic
            val buffer = ShortArray(sampleRate / 10)
            var phase0 = 0.0
            var phase1 = 0.0

            try {
                while (isActive) {
                    for (i in buffer.indices) {
                        val lfo = 0.8 + 0.2 * Math.sin(2.0 * Math.PI * 0.1 * (i + phase0) / sampleRate)
                        val val0 = Math.sin(phase0) * 0.6
                        val val1 = Math.sin(phase1) * 0.4
                        buffer[i] = ((val0 + val1) * lfo * Short.MAX_VALUE).toInt().toShort()

                        phase0 += 2.0 * Math.PI * f0 / sampleRate
                        phase1 += 2.0 * Math.PI * f1 / sampleRate
                        if (phase0 > 2.0 * Math.PI) phase0 -= 2.0 * Math.PI
                        if (phase1 > 2.0 * Math.PI) phase1 -= 2.0 * Math.PI
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
    }

    private fun stopSynthDrone() {
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.let {
                it.stop()
                it.release()
            }
        } catch (e: Exception) {
            // ignore
        }
        audioTrack = null
    }

    fun release() {
        stopSynthDrone()
        timerJob?.cancel()
        progressUpdaterJob?.cancel()
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun createSilenceWavFile(context: Context): File {
        val file = File(context.cacheDir, "silence.wav")
        if (file.exists() && file.length() > 1000) return file

        val sampleRate = 8000
        val channels = 1
        val byteRate = sampleRate * channels * 2
        val durationSeconds = 300 // 5 minutes
        val dataSize = byteRate * durationSeconds
        val totalSize = 36 + dataSize

        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalSize and 0xff).toByte()
        header[5] = ((totalSize shr 8) and 0xff).toByte()
        header[6] = ((totalSize shr 16) and 0xff).toByte()
        header[7] = ((totalSize shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16 // Subchunk1Size
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // PCM
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * 2).toByte()
        header[33] = 0
        header[34] = 16 // Bits per sample
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (dataSize and 0xff).toByte()
        header[41] = ((dataSize shr 8) and 0xff).toByte()
        header[42] = ((dataSize shr 16) and 0xff).toByte()
        header[43] = ((dataSize shr 24) and 0xff).toByte()

        try {
            FileOutputStream(file).use { out ->
                out.write(header)
                val buffer = ByteArray(4096)
                var written = 0
                while (written < dataSize) {
                    val toWrite = minOf(buffer.size, dataSize - written)
                    out.write(buffer, 0, toWrite)
                    written += toWrite
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return file
    }
}
