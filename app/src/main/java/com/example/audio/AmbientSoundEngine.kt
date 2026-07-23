package com.example.audio

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileOutputStream
import kotlin.math.*

object AmbientSoundEngine {
    private const val TAG = "AmbientSoundEngine"
    private const val SAMPLE_RATE = 22050 // Balanced sample rate for high-quality low-footprint loops

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var waterPlayer: ExoPlayer? = null
    private var bellsPlayer: ExoPlayer? = null
    private var conchPlayer: ExoPlayer? = null

    private var isInitialized = false

    // State flows for settings
    private val _isEnginePlaying = MutableStateFlow(false)
    val isEnginePlaying: StateFlow<Boolean> = _isEnginePlaying

    private val _masterVolume = MutableStateFlow(0.5f)
    val masterVolume: StateFlow<Float> = _masterVolume

    private val _waterVolume = MutableStateFlow(0.7f)
    val waterVolume: StateFlow<Float> = _waterVolume

    private val _bellsVolume = MutableStateFlow(0.6f)
    val bellsVolume: StateFlow<Float> = _bellsVolume

    private val _conchVolume = MutableStateFlow(0.5f)
    val conchVolume: StateFlow<Float> = _conchVolume

    private val _isWaterEnabled = MutableStateFlow(true)
    val isWaterEnabled: StateFlow<Boolean> = _isWaterEnabled

    private val _isBellsEnabled = MutableStateFlow(true)
    val isBellsEnabled: StateFlow<Boolean> = _isBellsEnabled

    private val _isConchEnabled = MutableStateFlow(true)
    val isConchEnabled: StateFlow<Boolean> = _isConchEnabled

    fun init(context: Context) {
        if (isInitialized) return
        isInitialized = true

        val appContext = context.applicationContext

        // Load persisted preferences from SharedPreferences
        val prefs = appContext.getSharedPreferences("ambient_sound_prefs", Context.MODE_PRIVATE)
        _masterVolume.value = prefs.getFloat("master_volume", 0.5f)
        _waterVolume.value = prefs.getFloat("water_volume", 0.7f)
        _bellsVolume.value = prefs.getFloat("bells_volume", 0.6f)
        _conchVolume.value = prefs.getFloat("conch_volume", 0.5f)
        _isWaterEnabled.value = prefs.getBoolean("water_enabled", true)
        _isBellsEnabled.value = prefs.getBoolean("bells_enabled", true)
        _isConchEnabled.value = prefs.getBoolean("conch_enabled", true)
        _isEnginePlaying.value = prefs.getBoolean("engine_playing", false)

        scope.launch {
            // Generate files if they don't exist
            val waterFile = getOrCreateWaterFile(appContext)
            val bellsFile = getOrCreateBellsFile(appContext)
            val conchFile = getOrCreateConchFile(appContext)

            withContext(Dispatchers.Main) {
                try {
                    waterPlayer = ExoPlayer.Builder(appContext).build().apply {
                        repeatMode = Player.REPEAT_MODE_ALL
                        setMediaItem(MediaItem.fromUri(Uri.fromFile(waterFile)))
                        prepare()
                    }

                    bellsPlayer = ExoPlayer.Builder(appContext).build().apply {
                        repeatMode = Player.REPEAT_MODE_ALL
                        setMediaItem(MediaItem.fromUri(Uri.fromFile(bellsFile)))
                        prepare()
                    }

                    conchPlayer = ExoPlayer.Builder(appContext).build().apply {
                        repeatMode = Player.REPEAT_MODE_ALL
                        setMediaItem(MediaItem.fromUri(Uri.fromFile(conchFile)))
                        prepare()
                    }

                    updateVolumes()

                    if (_isEnginePlaying.value) {
                        startAllPlayers()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun togglePlaying(context: Context) {
        _isEnginePlaying.value = !_isEnginePlaying.value
        persistSetting(context, "engine_playing", _isEnginePlaying.value)
        if (_isEnginePlaying.value) {
            startAllPlayers()
        } else {
            pauseAllPlayers()
        }
    }

    fun setMasterVolume(context: Context, volume: Float) {
        _masterVolume.value = volume.coerceIn(0f, 1f)
        persistSetting(context, "master_volume", _masterVolume.value)
        updateVolumes()
    }

    fun setWaterVolume(context: Context, volume: Float) {
        _waterVolume.value = volume.coerceIn(0f, 1f)
        persistSetting(context, "water_volume", _waterVolume.value)
        updateVolumes()
    }

    fun setBellsVolume(context: Context, volume: Float) {
        _bellsVolume.value = volume.coerceIn(0f, 1f)
        persistSetting(context, "bells_volume", _bellsVolume.value)
        updateVolumes()
    }

    fun setConchVolume(context: Context, volume: Float) {
        _conchVolume.value = volume.coerceIn(0f, 1f)
        persistSetting(context, "conch_volume", _conchVolume.value)
        updateVolumes()
    }

    fun toggleWater(context: Context) {
        _isWaterEnabled.value = !_isWaterEnabled.value
        persistSetting(context, "water_enabled", _isWaterEnabled.value)
        updateVolumes()
    }

    fun toggleBells(context: Context) {
        _isBellsEnabled.value = !_isBellsEnabled.value
        persistSetting(context, "bells_enabled", _isBellsEnabled.value)
        updateVolumes()
    }

    fun toggleConch(context: Context) {
        _isConchEnabled.value = !_isConchEnabled.value
        persistSetting(context, "conch_enabled", _isConchEnabled.value)
        updateVolumes()
    }

    private fun startAllPlayers() {
        waterPlayer?.play()
        bellsPlayer?.play()
        conchPlayer?.play()
    }

    private fun pauseAllPlayers() {
        waterPlayer?.pause()
        bellsPlayer?.pause()
        conchPlayer?.pause()
    }

    private fun updateVolumes() {
        val master = _masterVolume.value
        
        val waterVol = if (_isWaterEnabled.value) _waterVolume.value * master else 0f
        waterPlayer?.volume = waterVol

        val bellsVol = if (_isBellsEnabled.value) _bellsVolume.value * master else 0f
        bellsPlayer?.volume = bellsVol

        val conchVol = if (_isConchEnabled.value) _conchVolume.value * master else 0f
        conchPlayer?.volume = conchVol
    }

    private fun persistSetting(context: Context, key: String, value: Any) {
        val prefs = context.applicationContext.getSharedPreferences("ambient_sound_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            when (value) {
                is Float -> putFloat(key, value)
                is Boolean -> putBoolean(key, value)
                is String -> putString(key, value)
            }
            apply()
        }
    }

    fun release() {
        waterPlayer?.release()
        waterPlayer = null
        bellsPlayer?.release()
        bellsPlayer = null
        conchPlayer?.release()
        conchPlayer = null
        isInitialized = false
    }

    // --- AUDIO GENERATORS ---

    private fun getOrCreateWaterFile(context: Context): File {
        val file = File(context.cacheDir, "ambient_water.wav")
        if (file.exists() && file.length() > 1000) return file

        val durationSeconds = 12
        val totalSamples = SAMPLE_RATE * durationSeconds
        val dataSize = totalSamples * 2 // 16-bit

        val out = FileOutputStream(file)
        writeWavHeader(out, dataSize.toLong(), SAMPLE_RATE, 1, 16)

        // Pink/White noise generator with bandpass filter sweeping
        val random = java.util.Random()
        var lastOut = 0.0
        var filterState = 0.0

        for (i in 0 until totalSamples) {
            // Modulate filter cutoff frequency slowly between 0.05 and 0.15 (sweeps water lapping sounds)
            val lfo = 0.10 + 0.05 * sin(2.0 * Math.PI * 0.15 * i / SAMPLE_RATE)
            
            // Raw white noise
            val noise = random.nextGaussian() * 0.35
            
            // Low-pass Filter: y[n] = y[n-1] + lfo * (x[n] - y[n-1])
            filterState += lfo * (noise - filterState)
            
            // Combine with secondary gentle splash detail (band-pass filtered high noise)
            val highLfo = 0.05 + 0.02 * sin(2.0 * Math.PI * 0.8 * i / SAMPLE_RATE)
            val highDetail = (random.nextGaussian() * 0.08) * highLfo

            var sample = filterState + highDetail
            // Soft clipping
            sample = max(-1.0, min(1.0, sample))

            val shortSample = (sample * 32767).toInt().toShort()
            out.write(shortSample.toInt() and 0xFF)
            out.write((shortSample.toInt() shr 8) and 0xFF)
        }
        out.close()
        return file
    }

    private fun getOrCreateBellsFile(context: Context): File {
        val file = File(context.cacheDir, "ambient_bells.wav")
        if (file.exists() && file.length() > 1000) return file

        val durationSeconds = 20
        val totalSamples = SAMPLE_RATE * durationSeconds
        val dataSize = totalSamples * 2

        val out = FileOutputStream(file)
        writeWavHeader(out, dataSize.toLong(), SAMPLE_RATE, 1, 16)

        val buffer = DoubleArray(totalSamples)

        // Add a bell strike every 5 seconds (0s, 5s, 10s, 15s)
        val strikeInterval = 5 * SAMPLE_RATE
        for (strikeIdx in 0 until 4) {
            val startSample = strikeIdx * strikeInterval
            
            // Bell Harmonics (hum tone, fundamental, minor third, nominal, fifth, octave)
            val freqs = doubleArrayOf(350.0, 700.0, 840.0, 1050.0, 1400.0, 2100.0)
            val decays = doubleArrayOf(3.5, 2.5, 1.8, 1.2, 0.8, 0.4) // Exp decays in seconds
            val amps = doubleArrayOf(0.4, 0.3, 0.25, 0.15, 0.1, 0.05)

            for (i in 0 until (5 * SAMPLE_RATE)) {
                val currSample = startSample + i
                if (currSample >= totalSamples) break

                val t = i.toDouble() / SAMPLE_RATE
                var sampleVal = 0.0

                for (h in freqs.indices) {
                    val decay = exp(-t / decays[h])
                    sampleVal += amps[h] * decay * sin(2.0 * Math.PI * freqs[h] * t)
                }

                buffer[currSample] += sampleVal
            }
        }

        // Write buffer to file with soft clipping & normalization
        for (i in 0 until totalSamples) {
            var sample = buffer[i]
            sample = max(-1.0, min(1.0, sample * 0.8)) // Scale slightly to prevent overdrive
            val shortSample = (sample * 32767).toInt().toShort()
            out.write(shortSample.toInt() and 0xFF)
            out.write((shortSample.toInt() shr 8) and 0xFF)
        }
        out.close()
        return file
    }

    private fun getOrCreateConchFile(context: Context): File {
        val file = File(context.cacheDir, "ambient_conch.wav")
        if (file.exists() && file.length() > 1000) return file

        val durationSeconds = 24
        val totalSamples = SAMPLE_RATE * durationSeconds
        val dataSize = totalSamples * 2

        val out = FileOutputStream(file)
        writeWavHeader(out, dataSize.toLong(), SAMPLE_RATE, 1, 16)

        val buffer = DoubleArray(totalSamples)

        // Conch shell blow at 2s and 14s. Each blow lasts ~6 seconds.
        val blowStarts = intArrayOf(2 * SAMPLE_RATE, 14 * SAMPLE_RATE)
        val blowDuration = 6 * SAMPLE_RATE

        for (startSample in blowStarts) {
            for (i in 0 until blowDuration) {
                val currSample = startSample + i
                if (currSample >= totalSamples) break

                val t = i.toDouble() / SAMPLE_RATE
                
                // Breath envelope: slow rise, steady sustain, slow fall
                val envelope = if (t < 1.5) {
                    t / 1.5
                } else if (t < 4.5) {
                    1.0
                } else {
                    max(0.0, 1.0 - (t - 4.5) / 1.5)
                }

                // Low fundamental conch horn pitch with vibrato simulating breath instability
                val vibrato = 1.0 + 0.015 * sin(2.0 * Math.PI * 4.5 * t)
                val baseFreq = 230.0 * vibrato

                // Rich brassy harmonics (1st, 2nd, 3rd, 4th, 5th)
                var hornSound = 0.5 * sin(2.0 * Math.PI * baseFreq * t) +
                                0.35 * sin(2.0 * Math.PI * (baseFreq * 2.0) * t) +
                                0.2 * sin(2.0 * Math.PI * (baseFreq * 3.0) * t) +
                                0.1 * sin(2.0 * Math.PI * (baseFreq * 4.0) * t) +
                                0.05 * sin(2.0 * Math.PI * (baseFreq * 5.0) * t)

                // Soft-saturate to make it warm and organic
                hornSound = tanh(hornSound * 1.5)

                buffer[currSample] += hornSound * envelope * 0.45
            }
        }

        // Write buffer to file with clipping prevention
        for (i in 0 until totalSamples) {
            var sample = buffer[i]
            sample = max(-1.0, min(1.0, sample))
            val shortSample = (sample * 32767).toInt().toShort()
            out.write(shortSample.toInt() and 0xFF)
            out.write((shortSample.toInt() shr 8) and 0xFF)
        }
        out.close()
        return file
    }

    private fun writeWavHeader(out: FileOutputStream, totalAudioLen: Long, sampleRate: Int, channels: Int, bitsPerSample: Int) {
        val totalDataLen = totalAudioLen + 36
        val byteRate = (sampleRate * channels * bitsPerSample / 8).toLong()
        val header = ByteArray(44)

        header[0] = 'R'.code.toByte() // RIFF
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte() // WAVE
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte() // 'fmt ' chunk
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16 // 16 for PCM
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // Linear PCM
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
        header[32] = (channels * bitsPerSample / 8).toByte() // Block align
        header[33] = 0
        header[34] = bitsPerSample.toByte() // Bits per sample
        header[35] = 0
        header[36] = 'd'.code.toByte() // data chunk header
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (totalAudioLen and 0xff).toByte()
        header[41] = ((totalAudioLen shr 8) and 0xff).toByte()
        header[42] = ((totalAudioLen shr 16) and 0xff).toByte()
        header[43] = ((totalAudioLen shr 24) and 0xff).toByte()

        out.write(header, 0, 44)
    }
}
