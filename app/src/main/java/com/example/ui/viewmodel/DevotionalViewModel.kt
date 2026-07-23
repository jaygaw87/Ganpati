package com.example.ui.viewmodel

import android.app.Application
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MediaPlayerManager
import com.example.audio.AmbientSoundEngine
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.*

class DevotionalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DevotionalRepository = DevotionalRepository(AppDatabase.getDatabase(application).devotionalDao())
    private val prefs: SharedPreferences = application.getSharedPreferences("temple_prefs", Context.MODE_PRIVATE)
    private val devDataStore = com.example.data.DevotionalDataStore(application)

    // Settings
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    private val _isReminderEnabled = MutableStateFlow(prefs.getBoolean("reminder_enabled", true))
    val isReminderEnabled: StateFlow<Boolean> = _isReminderEnabled

    private val _reminderHour = MutableStateFlow(prefs.getInt("reminder_hour", 6))
    val reminderHour: StateFlow<Int> = _reminderHour

    private val _reminderMinute = MutableStateFlow(prefs.getInt("reminder_minute", 0))
    val reminderMinute: StateFlow<Int> = _reminderMinute

    private val _fontSizeMultiplier = MutableStateFlow(1.0f)
    val fontSizeMultiplier: StateFlow<Float> = _fontSizeMultiplier

    val languageCode: StateFlow<String> = devDataStore.selectedLanguage
        .stateIn(viewModelScope, SharingStarted.Eagerly, "en")

    val selectedDeityId: StateFlow<String> = devDataStore.selectedDeity
        .stateIn(viewModelScope, SharingStarted.Eagerly, "ganesha")

    val language: StateFlow<String> = devDataStore.selectedLanguage.map { code ->
        when (code) {
            "hi" -> "Hindi (हिन्दी)"
            "mr" -> "Marathi (मराठी)"
            else -> "English"
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, "English")

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Active Audio / Text Content
    private val _selectedContent = MutableStateFlow<ContentItem?>(null)
    val selectedContent: StateFlow<ContentItem?> = _selectedContent

    private val _isAutoScrollEnabled = MutableStateFlow(false)
    val isAutoScrollEnabled: StateFlow<Boolean> = _isAutoScrollEnabled

    // Favorites
    val favoritesList: StateFlow<List<FavoriteItem>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Jap Counter State
    private val _currentJapCount = MutableStateFlow(0)
    val currentJapCount: StateFlow<Int> = _currentJapCount

    val japHistory: StateFlow<List<JapRecord>> = repository.allJapRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isVibrationEnabled = MutableStateFlow(true)
    val isVibrationEnabled: StateFlow<Boolean> = _isVibrationEnabled

    private val _isSoundEnabled = MutableStateFlow(true)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled

    // Aggregated Jap Stats
    val todayJapCount: StateFlow<Int> = japHistory.map { records ->
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        records.filter { it.timestamp >= startOfToday }.sumOf { it.count }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val weeklyJapCount: StateFlow<Int> = japHistory.map { records ->
        val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
        records.filter { it.timestamp >= sevenDaysAgo }.sumOf { it.count }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val lifetimeJapCount: StateFlow<Int> = japHistory.map { records ->
        records.sumOf { it.count }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Wallpaper Categories
    val wallpaperList = flowOf(DevotionalContent.wallpapers)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- TEMPLE PROGRESSION & REWARDS STATE ---
    private val _templeXP = MutableStateFlow(prefs.getInt("temple_xp", 0))
    val templeXP: StateFlow<Int> = _templeXP

    private val _templeLevel = MutableStateFlow(calculateLevel(prefs.getInt("temple_xp", 0)))
    val templeLevel: StateFlow<Int> = _templeLevel

    private val _completedMalas = MutableStateFlow(prefs.getInt("completed_malas", 0))
    val completedMalas: StateFlow<Int> = _completedMalas

    private val _dailyStreak = MutableStateFlow(prefs.getInt("daily_streak", 1))
    val dailyStreak: StateFlow<Int> = _dailyStreak

    private val _templePoints = MutableStateFlow(prefs.getInt("temple_points", 50))
    val templePoints: StateFlow<Int> = _templePoints

    // Daily Activities Checklist
    private val _dailyDarshanClaimed = MutableStateFlow(prefs.getBoolean("darshan_claimed", false))
    val dailyDarshanClaimed: StateFlow<Boolean> = _dailyDarshanClaimed

    private val _dailyAartiClaimed = MutableStateFlow(prefs.getBoolean("aarti_claimed", false))
    val dailyAartiClaimed: StateFlow<Boolean> = _dailyAartiClaimed

    private val _dailyMantraClaimed = MutableStateFlow(prefs.getBoolean("mantra_claimed", false))
    val dailyMantraClaimed: StateFlow<Boolean> = _dailyMantraClaimed

    private val _dailyQuoteClaimed = MutableStateFlow(prefs.getBoolean("quote_claimed", false))
    val dailyQuoteClaimed: StateFlow<Boolean> = _dailyQuoteClaimed

    // Custom and Default Mantras
    val allMantras: StateFlow<List<MantraEntity>> = repository.allMantras
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeMantra = MutableStateFlow<MantraEntity?>(null)
    val activeMantra: StateFlow<MantraEntity?> = _activeMantra

    // Text to Speech
    private var tts: TextToSpeech? = null
    private val _isTtsReady = MutableStateFlow(false)

    init {
        AmbientSoundEngine.init(application)
        // Preload default mantras if none exist
        viewModelScope.launch(Dispatchers.IO) {
            repository.allMantras.first().let { list ->
                if (list.isEmpty()) {
                    val defaultMantras = listOf(
                        MantraEntity(text = "ॐ गं गणपतये नमः", translation = "Om Gan Ganapataye Namah - Salutations to the Lord of Ganas", isCustom = false),
                        MantraEntity(text = "गणपती बाप्पा मोरया", translation = "Ganapati Bappa Morya - Praise to the Father Ganesha", isCustom = false),
                        MantraEntity(text = "वक्रतुंड महाकाय", translation = "Vakratunda Mahakaya - O Lord of Curved Trunk and Large Body, shine upon us", isCustom = false),
                        MantraEntity(text = "गणेश गायत्री मंत्र", translation = "Om Ekadantaya Viddhmahe, Vakratundaya Dheemahi, Tanno Danti Prachodayat", isCustom = false)
                    )
                    defaultMantras.forEach { repository.insertMantra(it) }
                }
            }
        }

        // Check and Reset Daily Activities & Update Streak
        checkDailyStreakAndReset()

        // Schedule daily reminders if enabled
        if (_isReminderEnabled.value) {
            com.example.notification.MantraReminderScheduler.scheduleDailyReminder(
                application,
                _reminderHour.value,
                _reminderMinute.value
            )
        }
    }

    // --- METHODS ---
    fun setReminderEnabled(enabled: Boolean) {
        _isReminderEnabled.value = enabled
        prefs.edit().putBoolean("reminder_enabled", enabled).apply()
        if (enabled) {
            com.example.notification.MantraReminderScheduler.scheduleDailyReminder(
                getApplication(),
                _reminderHour.value,
                _reminderMinute.value
            )
        } else {
            com.example.notification.MantraReminderScheduler.cancelDailyReminder(getApplication())
        }
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        _reminderHour.value = hour
        _reminderMinute.value = minute
        prefs.edit()
            .putInt("reminder_hour", hour)
            .putInt("reminder_minute", minute)
            .apply()

        if (_isReminderEnabled.value) {
            com.example.notification.MantraReminderScheduler.scheduleDailyReminder(
                getApplication(),
                hour,
                minute
            )
        }
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setFontSize(size: Float) {
        _fontSizeMultiplier.value = size
    }

    fun setLanguage(lang: String) {
        val code = when (lang) {
            "Hindi" -> "hi"
            "Hindi (हिन्दी)" -> "hi"
            "Marathi" -> "mr"
            "Marathi (मराठी)" -> "mr"
            "en" -> "en"
            "hi" -> "hi"
            "mr" -> "mr"
            else -> "en"
        }
        viewModelScope.launch {
            devDataStore.saveLanguage(code)
        }
    }

    fun setDeity(deityId: String) {
        viewModelScope.launch {
            devDataStore.saveDeity(deityId)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectContent(item: ContentItem?) {
        _selectedContent.value = item
    }

    fun toggleAutoScroll() {
        _isAutoScrollEnabled.value = !_isAutoScrollEnabled.value
    }

    // Favorites
    fun toggleFavorite(itemId: String, category: String, title: String, subtitle: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val isFav = favoritesList.value.any { it.id == itemId }
            if (isFav) {
                repository.deleteFavorite(FavoriteItem(id = itemId, category = category, title = title, subtitle = subtitle))
            } else {
                repository.insertFavorite(FavoriteItem(id = itemId, category = category, title = title, subtitle = subtitle))
            }
        }
    }

    fun isFavorite(itemId: String): Flow<Boolean> {
        return favoritesList.map { list -> list.any { it.id == itemId } }
    }

    // Jap Counter (upgraded with audio clicks)
    fun incrementJap(context: Context) {
        _currentJapCount.value += 1

        // Vibration Feedback
        if (_isVibrationEnabled.value) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(45)
                }
            }
        }

        // Real-time wood clicking sound synthesis
        if (_isSoundEnabled.value) {
            viewModelScope.launch(Dispatchers.Default) {
                val sampleRate = 22050
                val buffer = ShortArray(1102) // 50ms click
                for (i in buffer.indices) {
                    val t = i.toDouble() / sampleRate
                    val env = Math.exp(-80.0 * t) // Rapidly decaying tick
                    buffer[i] = (Math.sin(2.0 * Math.PI * 650.0 * t) * env * 0.5 * Short.MAX_VALUE).toInt().toShort()
                }
                try {
                    val track = AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        buffer.size * 2,
                        AudioTrack.MODE_STATIC
                    )
                    track.write(buffer, 0, buffer.size)
                    track.play()
                    delay(60)
                    track.stop()
                    track.release()
                } catch (e: Exception) {
                    val toneGenerator = android.media.ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                    toneGenerator.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 80)
                }
            }
        }

        // Mala Completion Check (1 Mala = 108 chants)
        if (_currentJapCount.value > 0 && _currentJapCount.value % 108 == 0) {
            val newMalas = _completedMalas.value + 1
            _completedMalas.value = newMalas
            prefs.edit().putInt("completed_malas", newMalas).apply()
            grantXP(250) // Major XP reward!
            claimDailyMantra()
        }
    }

    fun toggleVibration() {
        _isVibrationEnabled.value = !_isVibrationEnabled.value
    }

    fun toggleSound() {
        _isSoundEnabled.value = !_isSoundEnabled.value
    }

    fun saveJapSession() {
        val count = _currentJapCount.value
        if (count > 0) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertJapRecord(JapRecord(count = count))
                withContext(Dispatchers.Main) {
                    _currentJapCount.value = 0
                }
            }
        }
    }

    fun resetCurrentJap() {
        _currentJapCount.value = 0
    }

    fun clearJapHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearJapHistory()
        }
    }

    // --- MANTRAS CRUD ---
    fun addMantra(text: String, translation: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertMantra(MantraEntity(text = text, translation = translation, isCustom = true))
        }
    }

    fun editMantra(mantra: MantraEntity, newText: String, newTranslation: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMantra(mantra.copy(text = newText, translation = newTranslation))
            if (_activeMantra.value?.id == mantra.id) {
                _activeMantra.value = _activeMantra.value?.copy(text = newText, translation = newTranslation)
            }
        }
    }

    fun deleteMantra(mantra: MantraEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMantra(mantra)
            if (_activeMantra.value?.id == mantra.id) {
                _activeMantra.value = null
            }
        }
    }

    fun toggleMantraFavorite(mantra: MantraEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = mantra.copy(isFavorite = !mantra.isFavorite)
            repository.updateMantra(updated)
            if (_activeMantra.value?.id == mantra.id) {
                _activeMantra.value = updated
            }
        }
    }

    fun selectMantra(mantra: MantraEntity) {
        _activeMantra.value = mantra
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMantra(mantra.copy(lastChanted = System.currentTimeMillis()))
        }
    }

    // TTS speak
    fun speakMantra(context: Context, text: String) {
        if (tts == null) {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    _isTtsReady.value = true
                    val localeHindi = Locale("hi", "IN")
                    val result = tts?.setLanguage(localeHindi)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.language = Locale.US
                    }
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
        } else if (_isTtsReady.value) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    // --- SPATIAL SOUND SYNTHESIZERS ---
    fun playBellSound() {
        viewModelScope.launch(Dispatchers.Default) {
            val sampleRate = 44100
            val durationMs = 1500
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            val freq = 880.0 // Crystal metallic bell base
            val overtones = listOf(1320.0, 1760.0, 2200.0, 2640.0)

            for (i in buffer.indices) {
                val t = i.toDouble() / sampleRate
                val env = Math.exp(-3.5 * t) // Organic metal ring decay
                var sample = Math.sin(2.0 * Math.PI * freq * t) * 0.4
                for (j in overtones.indices) {
                    val scale = 0.18 / (j + 1)
                    sample += Math.sin(2.0 * Math.PI * overtones[j] * t) * scale
                }
                buffer[i] = (sample * env * Short.MAX_VALUE).toInt().toShort()
            }

            try {
                val track = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    buffer.size * 2,
                    AudioTrack.MODE_STATIC
                )
                track.write(buffer, 0, buffer.size)
                track.play()
                delay(durationMs.toLong())
                track.stop()
                track.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playConchSound() {
        viewModelScope.launch(Dispatchers.Default) {
            val sampleRate = 44100
            val durationMs = 2800
            val numSamples = sampleRate * durationMs / 1000
            val buffer = ShortArray(numSamples)
            val freq = 115.0 // Sacred low horn sound

            for (i in buffer.indices) {
                val t = i.toDouble() / sampleRate
                // Divine horn swell envelope (linear rise first 600ms, then organic decay)
                val env = if (t < 0.6) {
                    t / 0.6
                } else {
                    Math.exp(-1.4 * (t - 0.6))
                }
                // Rich overtones to simulate physical conch air vibrations
                val val0 = Math.sin(2.0 * Math.PI * freq * t)
                val val1 = Math.sin(2.0 * Math.PI * (freq * 1.5) * t) * 0.35
                val val2 = Math.sin(2.0 * Math.PI * (freq * 2.0) * t) * 0.22
                val val3 = Math.sin(2.0 * Math.PI * (freq * 3.0) * t) * 0.1
                val sample = (val0 + val1 + val2 + val3) * env * 0.38
                buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }

            try {
                val track = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    buffer.size * 2,
                    AudioTrack.MODE_STATIC
                )
                track.write(buffer, 0, buffer.size)
                track.play()
                delay(durationMs.toLong())
                track.stop()
                track.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- GAME LOGIC ---
    fun grantXP(amount: Int) {
        val newXP = _templeXP.value + amount
        _templeXP.value = newXP
        prefs.edit().putInt("temple_xp", newXP).apply()

        val newLevel = calculateLevel(newXP)
        if (newLevel > _templeLevel.value) {
            _templeLevel.value = newLevel
        }

        // Grant temple points (redeemable rewards)
        val newPoints = _templePoints.value + (amount / 4).coerceAtLeast(1)
        _templePoints.value = newPoints
        prefs.edit().putInt("temple_points", newPoints).apply()
    }

    private fun calculateLevel(xp: Int): Int {
        return when {
            xp < 400 -> 1 // Beginner Devotee
            xp < 1200 -> 2 // Daily Devotee
            xp < 2500 -> 3 // Temple Sevak
            xp < 4500 -> 4 // Bhakta
            xp < 7500 -> 5 // Param Bhakta
            xp < 11000 -> 6 // Ganesh Premi
            else -> 7 // Siddhi Bhakta
        }
    }

    fun getLevelName(level: Int): String {
        return when (level) {
            1 -> "Beginner Devotee"
            2 -> "Daily Devotee"
            3 -> "Temple Sevak"
            4 -> "Bhakta"
            5 -> "Param Bhakta"
            6 -> "Ganesh Premi"
            else -> "Siddhi Bhakta"
        }
    }

    // Claim daily tasks
    fun claimDailyDarshan() {
        if (!_dailyDarshanClaimed.value) {
            _dailyDarshanClaimed.value = true
            prefs.edit().putBoolean("darshan_claimed", true).apply()
            grantXP(50)
        }
    }

    fun claimDailyAarti() {
        if (!_dailyAartiClaimed.value) {
            _dailyAartiClaimed.value = true
            prefs.edit().putBoolean("aarti_claimed", true).apply()
            grantXP(100)
        }
    }

    fun claimDailyMantra() {
        if (!_dailyMantraClaimed.value) {
            _dailyMantraClaimed.value = true
            prefs.edit().putBoolean("mantra_claimed", true).apply()
            grantXP(60)
        }
    }

    fun claimDailyQuote() {
        if (!_dailyQuoteClaimed.value) {
            _dailyQuoteClaimed.value = true
            prefs.edit().putBoolean("quote_claimed", true).apply()
            grantXP(30)
        }
    }

    private fun checkDailyStreakAndReset() {
        viewModelScope.launch {
            val lastDay = prefs.getInt("last_active_day", -1)
            val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            if (lastDay != currentDay) {
                // It is a new day! Reset daily tasks
                _dailyDarshanClaimed.value = false
                _dailyAartiClaimed.value = false
                _dailyMantraClaimed.value = false
                _dailyQuoteClaimed.value = false
                prefs.edit()
                    .putBoolean("darshan_claimed", false)
                    .putBoolean("aarti_claimed", false)
                    .putBoolean("mantra_claimed", false)
                    .putBoolean("quote_claimed", false)
                    .putInt("last_active_day", currentDay)
                    .apply()

                if (lastDay != -1) {
                    if ((currentDay - lastDay) == 1 || (currentDay - lastDay) < 0) { // Same year or wraparound
                        val newStreak = _dailyStreak.value + 1
                        _dailyStreak.value = newStreak
                        prefs.edit().putInt("daily_streak", newStreak).apply()
                        grantXP(25 * newStreak) // XP reward multiplier
                    } else if ((currentDay - lastDay) > 1) {
                        _dailyStreak.value = 1
                        prefs.edit().putInt("daily_streak", 1).apply()
                    }
                }
            }
        }
    }

    // Wallpaper State and Actions
    private val _favoriteWallpapers = MutableStateFlow<Set<String>>(
        prefs.getStringSet("favorite_wallpapers", emptySet()) ?: emptySet()
    )
    val favoriteWallpapers: StateFlow<Set<String>> = _favoriteWallpapers

    fun toggleFavoriteWallpaper(id: String) {
        val current = _favoriteWallpapers.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _favoriteWallpapers.value = current
        prefs.edit().putStringSet("favorite_wallpapers", current).apply()
    }

    fun setWallpaper(context: Context, resId: Int, flag: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val wallpaperManager = WallpaperManager.getInstance(context)
                val bitmap = BitmapFactory.decodeResource(context.resources, resId)
                if (bitmap != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        when (flag) {
                            1 -> wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                            2 -> wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                            3 -> {
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                            }
                        }
                    } else {
                        wallpaperManager.setBitmap(bitmap)
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Wallpaper set successfully!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to decode wallpaper", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to set wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun shareWallpaper(context: Context, name: String) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Shree Ganesh Wallpaper")
            putExtra(Intent.EXTRA_TEXT, "Beautiful Ganesha wallpaper '$name' shared from Shree Ganesh All in One App!")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Ganesha Wallpaper"))
    }

    override fun onCleared() {
        super.onCleared()
        MediaPlayerManager.release()
        AmbientSoundEngine.release()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            // ignore
        }
    }
}
