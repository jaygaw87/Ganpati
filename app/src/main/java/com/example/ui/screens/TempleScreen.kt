package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.MediaPlayerManager
import com.example.audio.AmbientSoundEngine
import com.example.ui.components.GaneshaAudioPlayerBottomSheet
import kotlin.math.roundToInt
import com.example.data.DevotionalContent
import com.example.data.MantraEntity
import com.example.ui.viewmodel.DevotionalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Offerings Enum
enum class Offering(val title: String, val icon: String, val xpReward: Int) {
    BELL("Ring Bell", "🔔", 10),
    FLOWERS("Offer Flowers", "🌸", 15),
    GARLAND("Offer Garland", "🌺", 20),
    COCONUT("Break Coconut", "🥥", 25),
    MODAK("Offer Modak", "🥮", 15),
    ABHISHEK_WATER("Abhishek (Water)", "💧", 30),
    ABHISHEK_MILK("Abhishek (Milk)", "🥛", 35),
    TILAK("Apply Tilak", "🔴", 15),
    LIGHT_DIYA("Light Diya", "🕯️", 20),
    BURN_INCENSE("Burn Incense", "💨", 20)
}

data class XpParticle(
    val id: Long,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val controlX: Float,
    val controlY: Float,
    val currentX: Float = 0f,
    val currentY: Float = 0f,
    val progress: Float = 0f,
    val alpha: Float = 1f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val delayMs: Int = 0,
    val text: String = "+XP"
)

data class DeityInfo(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameMr: String,
    val descEn: String,
    val descHi: String,
    val descMr: String,
    val imageResId: Int,
    val mantra: String,
    val themeColor: Color
)

val deities = listOf(
    DeityInfo("ganesha", "Lord Ganesha", "भगवान गणेश", "भगवान गणेश", "Lord of Auspicious Wisdom", "शुभ बुद्धि के स्वामी", "मांगल्य आणि बुद्धीचे स्वामी", R.drawable.img_hero_banner, "ॐ गं गणपतये नमः", Color(0xFFD84315)),
    DeityInfo("shiva", "Lord Shiva", "भगवान शिव", "भगवान शिव", "The Supreme Destroyer & Yogi", "परम संहारक और योगी", "परम संहारक आणि योगी", R.drawable.img_shiva, "ॐ नमः शिवाय", Color(0xFF006064)),
    DeityInfo("sai_baba", "Sai Baba", "साईं बाबा", "साईं बाबा", "The Saint of Shirdi", "शिर्डी के महान संत", "शिर्डीचे महान संत", R.drawable.img_sai_baba, "ॐ साईं राम", Color(0xFFE65100)),
    DeityInfo("swami_samarth", "Swami Samarth", "स्वामी समर्थ", "स्वामी समर्थ", "The Akkalkot Maharaj", "अक्कलकोट महाराज", "अक्कलकोटचे महाराज", R.drawable.img_swami_samarth, "श्री स्वामी समर्थ", Color(0xFF3E2723)),
    DeityInfo("lakshmi", "Goddess Lakshmi", "देवी लक्ष्मी", "देवी लक्ष्मी", "Goddess of Wealth & Abundance", "धन और समृद्धि की देवी", "धन आणि समृद्धीची देवी", R.drawable.img_lakshmi, "ॐ श्रीं महालक्ष्म्यै नमः", Color(0xFFC2185B)),
    DeityInfo("hanuman", "Lord Hanuman", "भगवान हनुमान", "भगवान हनुमान", "Symbol of Strength & Devotion", "भगवान हनुमान", "भगवान हनुमान", R.drawable.img_hanuman, "ॐ हनुमते नमः", Color(0xFFE64A19)),
    DeityInfo("dattatreya", "Lord Dattatreya", "भगवान दत्तात्रेय", "भगवान दत्तात्रेय", "The Holy Trimurti Avatar", "त्रिदेव के पवित्र अवतार", "त्रिदेवांचे पवित्र अवतार", R.drawable.img_swami_samarth, "ॐ द्रां दत्तात्रेयाय नमः", Color(0xFF4E342E)),
    DeityInfo("krishna", "Lord Krishna", "भगवान कृष्ण", "भगवान कृष्ण", "The Divine Guide & Cowherd", "दिव्य मार्गदर्शक और सारथी", "दिव्य मार्गदर्शक आणि सारथी", R.drawable.img_hero_banner, "हरे कृष्ण हरे कृष्ण कृष्ण कृष्ण हरे हरे", Color(0xFF0D47A1)),
    DeityInfo("durga", "Goddess Durga", "मां दुर्गा", "देवी दुर्गा", "The Invincible Divine Mother", "अजेय दिव्य शक्ति", "अजेय दिव्य शक्ती", R.drawable.img_lakshmi, "ॐ दुं दुर्गायै नमः", Color(0xFFB71C1C))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TempleScreen(
    viewModel: DevotionalViewModel,
    onNavigateToContent: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val selectedDeityId by viewModel.selectedDeityId.collectAsState()
    val activeLangCode by viewModel.languageCode.collectAsState()
    val currentDeity = remember(selectedDeityId) {
        deities.firstOrNull { it.id == selectedDeityId } ?: deities[0]
    }
    val deityName = when (activeLangCode) {
        "hi" -> currentDeity.nameHi
        "mr" -> currentDeity.nameMr
        else -> currentDeity.nameEn
    }
    val deityDesc = when (activeLangCode) {
        "hi" -> currentDeity.descHi
        "mr" -> currentDeity.descMr
        else -> currentDeity.descEn
    }

    // Screen States
    var currentSubTab by remember { mutableStateOf("MANDIR") } // MANDIR, WALLPAPER, JAP, JOURNEY
    var hasEnteredTemple by remember { mutableStateOf(false) }

    // Accessibility/Optimization States
    var isLowBatteryMode by remember { mutableStateOf(false) }
    var isColorBlindMode by remember { mutableStateOf(false) }

    // Daily States from ViewModel
    val xp by viewModel.templeXP.collectAsState()
    val level by viewModel.templeLevel.collectAsState()
    val completedMalas by viewModel.completedMalas.collectAsState()
    val streak by viewModel.dailyStreak.collectAsState()
    val points by viewModel.templePoints.collectAsState()

    val darshanClaimed by viewModel.dailyDarshanClaimed.collectAsState()
    val aartiClaimed by viewModel.dailyAartiClaimed.collectAsState()
    val mantraClaimed by viewModel.dailyMantraClaimed.collectAsState()
    val quoteClaimed by viewModel.dailyQuoteClaimed.collectAsState()

    // --- TEMPLE VIEW ENHANCEMENTS ---
    var isFestivalMode by remember { mutableStateOf(false) }
    var isNightMode by remember { mutableStateOf(false) }
    var showAmbientSettingsDialog by remember { mutableStateOf(false) }

    // Offer Animations Active Toggles
    var activeOfferingAnimation by remember { mutableStateOf<Offering?>(null) }
    var abhishekLiquid by remember { mutableStateOf<String?>(null) } // Water, Milk
    var offerMessage by remember { mutableStateOf("") }
    var flowerRainTrigger by remember { mutableStateOf(0) }

    // --- XP PARTICLE ANIMATION SYSTEM ---
    val activeXpParticles = remember { mutableStateListOf<XpParticle>() }

    val triggerXpAnimation: (Int, Float, Float) -> Unit = { amount, sourceX, sourceY ->
        val count = if (amount >= 100) 8 else if (amount >= 50) 6 else 4
        val targetX = 0.85f
        val targetY = 0.03f

        repeat(count) { index ->
            val id = System.nanoTime() + index
            val controlX = (sourceX + targetX) / 2f + ((0..20).random() - 10) / 100f
            val controlY = minOf(sourceY, targetY) - (10..30).random() / 100f

            val particle = XpParticle(
                id = id,
                startX = sourceX,
                startY = sourceY,
                endX = targetX,
                endY = targetY,
                controlX = controlX,
                controlY = controlY,
                progress = 0f,
                alpha = 1f,
                scale = 0.8f + (0..4).random() / 10f,
                rotation = (0..360).random().toFloat(),
                delayMs = index * 80,
                text = "+$amount XP"
            )
            activeXpParticles.add(particle)

            coroutineScope.launch {
                delay(particle.delayMs.toLong())
                val duration = 800L
                val startTime = System.currentTimeMillis()
                while (true) {
                    val elapsed = System.currentTimeMillis() - startTime
                    val t = (elapsed.toFloat() / duration).coerceIn(0f, 1f)

                    val u = 1f - t
                    val currX = u * u * particle.startX + 2f * u * t * particle.controlX + t * t * particle.endX
                    val currY = u * u * particle.startY + 2f * u * t * particle.controlY + t * t * particle.endY

                    val idx = activeXpParticles.indexOfFirst { it.id == id }
                    if (idx != -1) {
                        val p = activeXpParticles[idx]
                        activeXpParticles[idx] = p.copy(
                            progress = t,
                            currentX = currX,
                            currentY = currY,
                            alpha = if (t > 0.8f) (1f - t) / 0.2f else 1f,
                            scale = if (t < 0.2f) t / 0.2f * p.scale else if (t > 0.8f) ((1f - t) / 0.2f) * p.scale else p.scale,
                            rotation = p.rotation + 4f
                        )
                    }

                    if (t >= 1f) {
                        activeXpParticles.removeIf { it.id == id }
                        break
                    }
                    delay(16)
                }
            }
        }
    }

    // Bell Swing Animation
    val infiniteTransition = rememberInfiniteTransition()
    val bellRotation by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Glowing Aura Pulsing Animation
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Diyas Flicker Animation
    val diyaFlickerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Falling Petals System (State list of particles)
    val particles = remember { mutableStateListOf<Offset>() }
    LaunchedEffect(flowerRainTrigger) {
        if (flowerRainTrigger > 0) {
            particles.clear()
            // Spawn 35 particles with random initial horizontal positions
            for (i in 0..35) {
                particles.add(Offset(
                    x = (10..95).random().toFloat() / 100f,
                    y = -(10..50).random().toFloat() / 100f
                ))
            }
            // Animate fall
            for (step in 1..100) {
                delay(25)
                for (i in particles.indices) {
                    val current = particles[i]
                    particles[i] = Offset(
                        x = current.x + (Math.sin(step.toDouble() / 10.0 + i) * 0.003).toFloat(),
                        y = current.y + 0.015f
                    )
                }
            }
            particles.clear()
        }
    }

    // Incense Smoke particles
    val smokeParticles = remember { mutableStateListOf<Offset>() }
    LaunchedEffect(key1 = hasEnteredTemple, key2 = isLowBatteryMode) {
        if (!isLowBatteryMode) {
            while (true) {
                delay(120)
                if (smokeParticles.size < 12) {
                    smokeParticles.add(Offset(0.5f, 0.85f)) // Center bottom incense location
                }
                for (i in smokeParticles.indices.reversed()) {
                    val p = smokeParticles[i]
                    val newY = p.y - 0.02f
                    val newX = p.x + (Math.sin(newY.toDouble() * 30.0 + i) * 0.008).toFloat()
                    if (newY < 0.35f) {
                        smokeParticles.removeAt(i)
                    } else {
                        smokeParticles[i] = Offset(newX, newY)
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNightMode) Color(0xFF140B24) else Color(0xFFFFF7EE))
    ) {

        // --- ENTRANCE GATES VS MAIN TEMPLE SYSTEM ---
        if (!hasEnteredTemple) {
            // PHASE 1: TEMPLE ENTRANCE
            TempleEntranceView(
                isNightMode = isNightMode,
                isFestivalMode = isFestivalMode,
                bellRotation = bellRotation,
                onEnter = {
                    hasEnteredTemple = true
                    viewModel.playConchSound()
                    viewModel.claimDailyDarshan()
                    triggerXpAnimation(50, 0.5f, 0.6f)
                },
                onToggleNight = { isNightMode = !isNightMode },
                onToggleFestival = { isFestivalMode = !isFestivalMode }
            )
        } else {
            // PHASE 2, 3, 4, 5 ACTIVE TEMPLE HUB
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar (Status indicators, Streak, Level, Toggle buttons)
                TempleHeaderBar(
                    viewModel = viewModel,
                    xp = xp,
                    level = level,
                    streak = streak,
                    points = points,
                    isNightMode = isNightMode,
                    isFestivalMode = isFestivalMode,
                    isLowBatteryMode = isLowBatteryMode,
                    isColorBlindMode = isColorBlindMode,
                    onToggleNight = { isNightMode = !isNightMode },
                    onToggleFestival = { isFestivalMode = !isFestivalMode },
                    onToggleLowBattery = { isLowBatteryMode = !isLowBatteryMode },
                    onToggleColorBlind = { isColorBlindMode = !isColorBlindMode },
                    onExitTemple = { hasEnteredTemple = false },
                    onOpenAmbientSettings = { showAmbientSettingsDialog = true }
                )

                // Sub-Tab Navigation
                TabRow(
                    selectedTabIndex = when (currentSubTab) {
                        "MANDIR" -> 0
                        "WALLPAPER" -> 1
                        "JAP" -> 2
                        else -> 3
                    },
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFFF57C00),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    val tabs = listOf(
                        Triple("MANDIR", "Mandir", Icons.Default.TempleHindu),
                        Triple("WALLPAPER", "Wallpapers", Icons.Default.Wallpaper),
                        Triple("JAP", "Jap Room", Icons.Default.TouchApp),
                        Triple("JOURNEY", "Journey", Icons.Default.WorkspacePremium)
                    )
                    tabs.forEach { (tabId, label, icon) ->
                        Tab(
                            selected = currentSubTab == tabId,
                            onClick = { currentSubTab = tabId },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp)) },
                            text = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                // Main Area depending on current tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentSubTab) {
                        "MANDIR" -> {
                            MainTempleSanctum(
                                viewModel = viewModel,
                                currentDeity = currentDeity,
                                deityName = deityName,
                                deityDesc = deityDesc,
                                auraScale = auraScale,
                                isFestivalMode = isFestivalMode,
                                isNightMode = isNightMode,
                                isLowBatteryMode = isLowBatteryMode,
                                isColorBlindMode = isColorBlindMode,
                                diyaFlickerAlpha = diyaFlickerAlpha,
                                bellRotation = bellRotation,
                                activeOfferingAnimation = activeOfferingAnimation,
                                abhishekLiquid = abhishekLiquid,
                                flowerParticles = particles,
                                smokeParticles = smokeParticles,
                                onTriggerOffering = { offering ->
                                    activeOfferingAnimation = offering
                                    if (offering == Offering.ABHISHEK_WATER) {
                                        abhishekLiquid = "Water"
                                    } else if (offering == Offering.ABHISHEK_MILK) {
                                        abhishekLiquid = "Milk"
                                    } else {
                                        abhishekLiquid = null
                                    }

                                    // Trigger special sound or particles
                                    if (offering == Offering.BELL) {
                                        viewModel.playBellSound()
                                    } else if (offering == Offering.COCONUT) {
                                        viewModel.playConchSound()
                                    } else if (offering == Offering.FLOWERS || offering == Offering.GARLAND) {
                                        flowerRainTrigger++
                                    }

                                    viewModel.grantXP(offering.xpReward)
                                    triggerXpAnimation(offering.xpReward, 0.5f, 0.85f)
                                    coroutineScope.launch {
                                        delay(3000)
                                        if (activeOfferingAnimation == offering) {
                                            activeOfferingAnimation = null
                                            abhishekLiquid = null
                                        }
                                    }
                                }
                            )
                        }
                        "WALLPAPER" -> {
                            WallpaperScreen(viewModel = viewModel)
                        }
                        "JAP" -> {
                            MeditationJapRoom(
                                viewModel = viewModel,
                                isColorBlindMode = isColorBlindMode,
                                isNightMode = isNightMode,
                                isLowBatteryMode = isLowBatteryMode,
                                mantraClaimed = mantraClaimed
                            )
                        }
                        "JOURNEY" -> {
                            JourneyDashboard(
                                viewModel = viewModel,
                                xp = xp,
                                level = level,
                                streak = streak,
                                points = points,
                                darshanClaimed = darshanClaimed,
                                aartiClaimed = aartiClaimed,
                                mantraClaimed = mantraClaimed,
                                quoteClaimed = quoteClaimed
                            )
                        }
                    }

                    // Floating banner messages (Offerings, Daily Darshan etc.)
                    if (offerMessage.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                                .shadow(8.dp, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFD84315),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = offerMessage,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Divine Ganesha Mantra Player persistent at the bottom of the active temple screen
                GaneshaMantraPlayer(
                    viewModel = viewModel,
                    onNavigateToContent = onNavigateToContent,
                    currentDeity = currentDeity,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // --- FULL-SCREEN XP PARTICLE ANIMATION OVERLAY ---
        if (activeXpParticles.isNotEmpty()) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val width = maxWidth
                val height = maxHeight
                val particlesSnapshot = activeXpParticles.toList()
                particlesSnapshot.forEach { particle ->
                    if (particle.progress > 0f) {
                        Box(
                            modifier = Modifier
                                .offset(x = width * particle.currentX, y = height * particle.currentY)
                                .scale(particle.scale)
                                .alpha(particle.alpha)
                                .rotate(particle.rotation)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFFFFF176), Color(0xFFFF8F00))
                                    ),
                                    shape = CircleShape
                                )
                                .border(1.dp, Color.White, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "⭐",
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = particle.text,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAmbientSettingsDialog) {
            AmbientSettingsDialog(
                context = context,
                onDismiss = { showAmbientSettingsDialog = false }
            )
        }
    }
}

@Composable
fun AmbientSettingsDialog(
    context: Context,
    onDismiss: () -> Unit
) {
    val isAmbientPlaying by AmbientSoundEngine.isEnginePlaying.collectAsState()
    val masterVolume by AmbientSoundEngine.masterVolume.collectAsState()
    val waterVolume by AmbientSoundEngine.waterVolume.collectAsState()
    val bellsVolume by AmbientSoundEngine.bellsVolume.collectAsState()
    val conchVolume by AmbientSoundEngine.conchVolume.collectAsState()
    val isWaterEnabled by AmbientSoundEngine.isWaterEnabled.collectAsState()
    val isBellsEnabled by AmbientSoundEngine.isBellsEnabled.collectAsState()
    val isConchEnabled by AmbientSoundEngine.isConchEnabled.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Tune",
                    tint = Color(0xFFD84315),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Mandir Soundscape Settings",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Listen to a serene, layered loop of sacred temple bells, flowing waters, and resonant conch shell blows to enrich your virtual worship experience.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                // Master Play/Pause Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (isAmbientPlaying) Color(0xFFFFF0E0) else Color(0xFFF5F5F5)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isAmbientPlaying) Color(0xFFD84315).copy(alpha = 0.25f) else Color.LightGray.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isAmbientPlaying) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Play State",
                                tint = if (isAmbientPlaying) Color(0xFFD84315) else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isAmbientPlaying) "Ambience Active" else "Ambience Paused",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isAmbientPlaying) Color(0xFFD84315) else Color.DarkGray
                                )
                                Text(
                                    text = if (isAmbientPlaying) "Saffron loops playing..." else "Tap to start serene loop",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        Switch(
                            checked = isAmbientPlaying,
                            onCheckedChange = { AmbientSoundEngine.togglePlaying(context) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFFD84315)
                            )
                        )
                    }
                }

                if (isAmbientPlaying) {
                    // Master Volume Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Master Volume",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF3E2723)
                            )
                            Text(
                                text = "${(masterVolume * 100).roundToInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD84315)
                            )
                        }
                        Slider(
                            value = masterVolume,
                            onValueChange = { AmbientSoundEngine.setMasterVolume(context, it) },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFD84315),
                                activeTrackColor = Color(0xFFD84315),
                                inactiveTrackColor = Color(0xFFD84315).copy(alpha = 0.24f)
                            )
                        )
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Layer Toggles & Sub-sliders
                    Text(
                        text = "Customize Soundscape Layers",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    // 1. Flowing Water Layer
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isWaterEnabled,
                                    onCheckedChange = { AmbientSoundEngine.toggleWater(context) },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD84315))
                                )
                                Text(
                                    text = "Flowing Water Stream",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isWaterEnabled) Color.Black else Color.Gray
                                )
                            }
                            if (isWaterEnabled) {
                                Text(
                                    text = "${(waterVolume * 100).roundToInt()}%",
                                    fontSize = 11.sp,
                                    color = Color(0xFFD84315)
                                )
                            }
                        }
                        if (isWaterEnabled) {
                            Slider(
                                value = waterVolume,
                                onValueChange = { AmbientSoundEngine.setWaterVolume(context, it) },
                                modifier = Modifier.padding(start = 32.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF42A5F5),
                                    activeTrackColor = Color(0xFF42A5F5),
                                    inactiveTrackColor = Color(0xFF42A5F5).copy(alpha = 0.24f)
                                )
                            )
                        }
                    }

                    // 2. Temple Bells Layer
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isBellsEnabled,
                                    onCheckedChange = { AmbientSoundEngine.toggleBells(context) },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD84315))
                                )
                                Text(
                                    text = "Resonant Copper Bells",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isBellsEnabled) Color.Black else Color.Gray
                                )
                            }
                            if (isBellsEnabled) {
                                Text(
                                    text = "${(bellsVolume * 100).roundToInt()}%",
                                    fontSize = 11.sp,
                                    color = Color(0xFFD84315)
                                )
                            }
                        }
                        if (isBellsEnabled) {
                            Slider(
                                value = bellsVolume,
                                onValueChange = { AmbientSoundEngine.setBellsVolume(context, it) },
                                modifier = Modifier.padding(start = 32.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFFFFB300),
                                    activeTrackColor = Color(0xFFFFB300),
                                    inactiveTrackColor = Color(0xFFFFB300).copy(alpha = 0.24f)
                                )
                            )
                        }
                    }

                    // 3. Conch Shell Layer
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isConchEnabled,
                                    onCheckedChange = { AmbientSoundEngine.toggleConch(context) },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD84315))
                                )
                                Text(
                                    text = "Distant Sacred Conch",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isConchEnabled) Color.Black else Color.Gray
                                )
                            }
                            if (isConchEnabled) {
                                Text(
                                    text = "${(conchVolume * 100).roundToInt()}%",
                                    fontSize = 11.sp,
                                    color = Color(0xFFD84315)
                                )
                            }
                        }
                        if (isConchEnabled) {
                            Slider(
                                value = conchVolume,
                                onValueChange = { AmbientSoundEngine.setConchVolume(context, it) },
                                modifier = Modifier.padding(start = 32.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF8D6E63),
                                    activeTrackColor = Color(0xFF8D6E63),
                                    inactiveTrackColor = Color(0xFF8D6E63).copy(alpha = 0.24f)
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315))
            ) {
                Text("Close", color = Color.White)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}

// ==========================================
// 1. TEMPLE ENTRANCE SUB-SCREEN
// ==========================================
@Composable
fun TempleEntranceView(
    isNightMode: Boolean,
    isFestivalMode: Boolean,
    bellRotation: Float,
    onEnter: () -> Unit,
    onToggleNight: () -> Unit,
    onToggleFestival: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isNightMode) listOf(Color(0xFF1B0F2A), Color(0xFF0F071C))
                    else listOf(Color(0xFFFFCC80), Color(0xFFFFF3E0))
                )
            )
    ) {
        // Celestial Sun / Moon glow background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerSun = Offset(size.width / 2, size.height * 0.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isNightMode) listOf(Color(0xFF9C27B0).copy(alpha = 0.2f), Color.Transparent)
                    else listOf(Color(0xFFFFB74D).copy(alpha = 0.4f), Color.Transparent),
                    center = centerSun,
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = centerSun
            )
        }

        // Decorative Flower Garland at top edge
        FlowerGarlandHeader(isFestivalMode = isFestivalMode)

        // Column content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Temple Entrance Header text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "WELCOME TO THE SACRED SANCTUM",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD84315),
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Siddhivinayak Mandir",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isNightMode) Color.White else Color(0xFF3E2723),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Step inside to perform your auspicious daily rituals",
                    fontSize = 12.sp,
                    color = if (isNightMode) Color.White.copy(alpha = 0.7f) else Color(0xFF5D4037),
                    textAlign = TextAlign.Center
                )
            }

            // Majestic Traditional Temple Arch Representation
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Background Temple gate vector
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Temple Entrance Arch",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Overlap dark semi-transparency
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )

                // Big Golden Hanging bells
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Left bell",
                        tint = Color(0xFFFFF176),
                        modifier = Modifier
                            .size(42.dp)
                            .rotate(bellRotation)
                    )
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Right bell",
                        tint = Color(0xFFFFF176),
                        modifier = Modifier
                            .size(42.dp)
                            .rotate(-bellRotation)
                    )
                }

                // Lit Diya at Arch feet
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    repeat(3) {
                        Text(text = "🕯️", fontSize = 24.sp, modifier = Modifier.shadow(4.dp, CircleShape))
                    }
                }

                // Om Symbol
                Text(
                    text = "ॐ",
                    color = Color(0xFFFFB300),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.shadow(8.dp)
                )
            }

            // Quick Configuration Toggles
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleNight,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = if (isNightMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Night toggle",
                        tint = if (isNightMode) Color(0xFFFFB300) else Color(0xFF3E2723)
                    )
                }

                IconButton(
                    onClick = onToggleFestival,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Celebration,
                        contentDescription = "Festival Decor Toggle",
                        tint = if (isFestivalMode) Color(0xFFD84315) else Color.Gray
                    )
                }
            }

            // "Enter Temple" Button
            Button(
                onClick = onEnter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp))
                    .testTag("enter_temple_btn"),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD84315),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.TempleHindu, contentDescription = "Enter")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enter Temple (गृह प्रवेश)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// 2. MAIN TEMPLE SANCTUM SUB-SCREEN
// ==========================================
@Composable
fun MainTempleSanctum(
    viewModel: DevotionalViewModel,
    currentDeity: DeityInfo,
    deityName: String,
    deityDesc: String,
    auraScale: Float,
    isFestivalMode: Boolean,
    isNightMode: Boolean,
    isLowBatteryMode: Boolean,
    isColorBlindMode: Boolean,
    diyaFlickerAlpha: Float,
    bellRotation: Float,
    activeOfferingAnimation: Offering?,
    abhishekLiquid: String?,
    flowerParticles: List<Offset>,
    smokeParticles: List<Offset>,
    onTriggerOffering: (Offering) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val displayMetrics = context.resources.displayMetrics
    val screenWidth = displayMetrics.widthPixels
    val screenHeight = displayMetrics.heightPixels
    var isMushikaBlessed by remember { mutableStateOf(false) }
    var isModakBlessed by remember { mutableStateOf(false) }
    var isGaneshaBlessed by remember { mutableStateOf(false) }
    val activeLangCode by viewModel.languageCode.collectAsState()

    var showOfferingsRow by remember { mutableStateOf(false) }
    val fabPaddingBottom by animateDpAsState(
        targetValue = if (showOfferingsRow) 120.dp else 16.dp,
        label = "FabPadding"
    )

    Box(modifier = Modifier.fillMaxSize()) {

        // --- DEVOTIONAL CANVAS DRAWING ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Draw glowing, pulsating rays around Lord Ganesha's center
            val ganeshaCenter = Offset(width / 2, height * 0.35f)
            if (!isLowBatteryMode) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFD700).copy(alpha = 0.4f * auraScale),
                            Color(0xFFE65100).copy(alpha = 0.1f * auraScale),
                            Color.Transparent
                        ),
                        center = ganeshaCenter,
                        radius = width * 0.5f
                    ),
                    radius = width * 0.5f,
                    center = ganeshaCenter
                )

                // Morning Sun Rays representation or Night Divine Sparkles
                if (!isNightMode) {
                    val numRays = 12
                    for (i in 0 until numRays) {
                        val angle = (i * 2 * Math.PI / numRays) + (auraScale * 0.05)
                        val endX = ganeshaCenter.x + width * 0.6f * cos(angle).toFloat()
                        val endY = ganeshaCenter.y + width * 0.6f * sin(angle).toFloat()
                        drawLine(
                            color = Color(0xFFFFE082).copy(alpha = 0.08f),
                            start = ganeshaCenter,
                            end = Offset(endX, endY),
                            strokeWidth = 14.dp.toPx()
                        )
                    }
                }
            }

            // 2. Draw traditional stone pillars representation at the sides
            val pillarWidth = 40.dp.toPx()
            // Left Pillar
            drawRect(
                brush = Brush.linearGradient(
                    colors = if (isNightMode) listOf(Color(0xFF2D2336), Color(0xFF1B1421))
                    else listOf(Color(0xFF8D6E63), Color(0xFF5D4037))
                ),
                topLeft = Offset(0f, 0f),
                size = androidx.compose.ui.geometry.Size(pillarWidth, height)
            )
            // Right Pillar
            drawRect(
                brush = Brush.linearGradient(
                    colors = if (isNightMode) listOf(Color(0xFF1B1421), Color(0xFF2D2336))
                    else listOf(Color(0xFF5D4037), Color(0xFF8D6E63))
                ),
                topLeft = Offset(width - pillarWidth, 0f),
                size = androidx.compose.ui.geometry.Size(pillarWidth, height)
            )

            // 3. Abhishek liquid streaming animation in real-time
            if (abhishekLiquid != null) {
                val streamColor = if (abhishekLiquid == "Milk") Color(0xFFFFFBF0) else Color(0xFFE0F7FA).copy(alpha = 0.8f)
                val streamWidth = 18.dp.toPx()
                // Main stream from top center down to Ganesha center
                drawRect(
                    color = streamColor,
                    topLeft = Offset(width / 2 - streamWidth / 2, 0f),
                    size = androidx.compose.ui.geometry.Size(streamWidth, ganeshaCenter.y + 10.dp.toPx())
                )
                // Splashes at Ganesha head
                drawCircle(
                    color = streamColor,
                    radius = streamWidth * 0.9f,
                    center = ganeshaCenter - Offset(0f, 15.dp.toPx())
                )
            }
        }

        // Floating incense smoke particles
        if (!isLowBatteryMode) {
            smokeParticles.forEach { particle ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {}
                ) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (particle.x * screenWidth).toInt() / 2,
                                    (particle.y * screenHeight).toInt() / 2
                                )
                            }
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f * (1f - particle.y)))
                    )
                }
            }
        }

        // Falling Flower Petals Overlay
        flowerParticles.forEach { particle ->
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (particle.x * screenWidth).toInt() / 2,
                            (particle.y * screenHeight).toInt() / 2
                        )
                    }
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFD81B60).copy(alpha = 0.85f))
            )
        }

        // Hanging marigold flowers at top
        FlowerGarlandHeader(isFestivalMode = isFestivalMode)

        // Main Center: LORD GANESHA IDOL ON THRONE
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Deity Selection Slider at top of Mandir Sanctum
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("deity_picker_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ACTIVE DEITY / सक्रिय देवता",
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = currentDeity.themeColor,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = deityName,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = currentDeity.themeColor
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(deities) { deity ->
                            val isSelected = deity.id == currentDeity.id
                            val deityCircleName = when (activeLangCode) {
                                "hi" -> deity.nameHi
                                "mr" -> deity.nameMr
                                else -> deity.nameEn
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { viewModel.setDeity(deity.id) }
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) currentDeity.themeColor else Color.Transparent)
                                        .padding(if (isSelected) 2.dp else 0.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, if (isSelected) Color.White else Color.Gray.copy(alpha = 0.3f), CircleShape)
                                ) {
                                    Image(
                                        painter = painterResource(id = deity.imageResId),
                                        contentDescription = deityCircleName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = deityCircleName.split(" ").last(),
                                    fontSize = 8.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) currentDeity.themeColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Golden Hanging Bell
            IconButton(
                onClick = { onTriggerOffering(Offering.BELL) },
                modifier = Modifier.rotate(bellRotation)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Hanging temple bell",
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // The Ganesha Idol Box
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .border(BorderStroke(3.dp, Color(0xFFFFD700)), CircleShape)
                    .clickable {
                        isGaneshaBlessed = true
                        viewModel.playBellSound()
                        coroutineScope.launch {
                            delay(4000)
                            isGaneshaBlessed = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = currentDeity.imageResId),
                    contentDescription = "$deityName Divine Idol",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Glowing overlay on click
                if (isGaneshaBlessed) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFB300).copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✋ Blessing",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.shadow(4.dp)
                        )
                    }
                }
            }

            // Ganesha Crown Title
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = deityName,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isNightMode) Color(0xFFFFC107) else currentDeity.themeColor,
                modifier = Modifier.shadow(2.dp)
            )
            Text(
                text = deityDesc,
                fontSize = 11.sp,
                color = if (isNightMode) Color.White.copy(alpha = 0.8f) else Color(0xFF5D4037)
            )

            // Bottom base layout: Mushika, Diyas, Modak
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Mushika (Mouse)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        isMushikaBlessed = true
                        viewModel.playBellSound()
                        coroutineScope.launch {
                            delay(4000)
                            isMushikaBlessed = false
                        }
                    }
                ) {
                    Text(
                        text = "🐭",
                        fontSize = 28.sp,
                        modifier = Modifier.rotate(if (isMushikaBlessed) bellRotation * 2f else 0f)
                    )
                    Text(
                        text = if (isMushikaBlessed) "Wish Sent! ✨" else "Mushak",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD84315)
                    )
                }

                // Lit Diya
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.clickable { onTriggerOffering(Offering.LIGHT_DIYA) }
                ) {
                    Text(
                        text = "🕯️",
                        fontSize = 32.sp,
                        modifier = Modifier.scale(if (activeOfferingAnimation == Offering.LIGHT_DIYA) 1.2f else 1.0f)
                    )
                    // Flicker aura
                    if (activeOfferingAnimation == Offering.LIGHT_DIYA) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD54F).copy(alpha = 0.3f * diyaFlickerAlpha))
                        )
                    }
                }

                // Interactive Modak Basket
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        isModakBlessed = true
                        viewModel.playBellSound()
                        coroutineScope.launch {
                            delay(4000)
                            isModakBlessed = false
                        }
                    }
                ) {
                    Text(
                        text = "🥮",
                        fontSize = 28.sp,
                        modifier = Modifier.scale(if (isModakBlessed) 1.25f else 1.0f)
                    )
                    Text(
                        text = if (isModakBlessed) "Prosperity! 💰" else "Modak Basket",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD84315)
                    )
                }
            }
        }

        // --- SCROLLABLE ROW OF OFFERINGS AT THE BOTTOM (COLLAPSED BY DEFAULT INSIDE FAB) ---
        AnimatedVisibility(
            visible = showOfferingsRow,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                    .padding(bottom = 24.dp, top = 12.dp)
            ) {
                Text(
                    text = "PERFORM DARSHAN OFFERINGS (पूजा आणि अभिषेक)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD700),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    letterSpacing = 1.2.sp
                )

                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Offering.values().forEach { off ->
                        val isActive = activeOfferingAnimation == off
                        Card(
                            modifier = Modifier
                                .width(115.dp)
                                .height(88.dp)
                                .clickable { onTriggerOffering(off) }
                                .testTag("offering_btn_${off.name}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) Color(0xFFD84315) else Color.White.copy(alpha = 0.9f)
                            ),
                            border = BorderStroke(
                                width = 1.2.dp,
                                color = if (isActive) Color(0xFFFFD700) else Color(0xFFD84315).copy(alpha = 0.25f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = off.icon, fontSize = 26.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = off.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color.White else Color(0xFF3E2723),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Toggle FAB for Offerings row (Puja Plate)
        ExtendedFloatingActionButton(
            onClick = { showOfferingsRow = !showOfferingsRow },
            icon = {
                Text(
                    text = if (showOfferingsRow) "✕" else "🪔",
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = if (showOfferingsRow) "Close Puja" else "Offer Puja",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            containerColor = Color(0xFFD84315),
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = fabPaddingBottom, end = 16.dp)
                .testTag("toggle_offerings_fab")
        )
    }
}

// ==========================================
// 3. INTERACTIVE AARTI PUJA ROOM
// ==========================================
@Composable
fun InteractiveAartiRoom(
    viewModel: DevotionalViewModel,
    currentDeity: DeityInfo,
    deityName: String,
    deityDesc: String,
    auraScale: Float,
    isNightMode: Boolean,
    aartiClaimed: Boolean,
    onAartiComplete: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Aarti State
    var plateAngle by remember { mutableStateOf(0f) }
    var completeCirclesCount by remember { mutableStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    var lastAngle by remember { mutableStateOf(0f) }

    // Visual indicators
    val infiniteTransition = rememberInfiniteTransition()
    val textPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNightMode) Color(0xFF1F0B1F) else Color(0xFFFFF9F2))
    ) {

        // Main Instruction Overlay
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SACRED AARTI ROOM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD84315),
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Hold & Drag Aarti Plate in Circles",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Complete 3 circular rotations around $deityName's shrine to perform Aarti",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        // Ganesha Shrine core with glowing Aura
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.Center)
                .clip(CircleShape)
                .border(BorderStroke(3.dp, Color(0xFFFFD700)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = currentDeity.imageResId),
                contentDescription = "$deityName Aarti Idol",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Pulsing Gold Halo overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFD54F).copy(alpha = 0.15f * auraScale))
            )
        }

        // Circular Draggable Area Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val dx = offset.x - size.width / 2
                            val dy = offset.y - size.height / 2
                            lastAngle = Math
                                .toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                                .toFloat()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val position = change.position
                            val dx = position.x - size.width / 2
                            val dy = position.y - size.height / 2
                            val angle = Math
                                .toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                                .toFloat()

                            var delta = angle - lastAngle
                            if (delta < -180f) delta += 360f
                            if (delta > 180f) delta -= 360f

                            plateAngle += delta
                            lastAngle = angle

                            // Track circle rotations (360 degrees = 1 circle)
                            if (plateAngle >= 360f) {
                                completeCirclesCount++
                                plateAngle -= 360f
                                viewModel.playBellSound()
                                viewModel.playConchSound()
                            } else if (plateAngle <= -360f) {
                                completeCirclesCount++
                                plateAngle += 360f
                                viewModel.playBellSound()
                                viewModel.playConchSound()
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                        }
                    )
                }
        ) {
            val centerWidth = maxWidth.value
            val centerHeight = maxHeight.value

            // Draw guiding circles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val trackRadius = size.width * 0.38f

                // Dotted Aarti path
                drawCircle(
                    color = Color(0xFFD84315).copy(alpha = 0.25f),
                    radius = trackRadius,
                    center = center,
                    style = Stroke(
                        width = 3.dp.toPx()
                    )
                )

                // Dragging guide indicator sparkles
                val rRad = trackRadius
                val currentRad = Math.toRadians(plateAngle.toDouble())
                val plateX = center.x + rRad * cos(currentRad).toFloat()
                val plateY = center.y + rRad * sin(currentRad).toFloat()

                // Draw Golden Aarti Plate Graphic representation
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF176), Color(0xFFFFB300), Color(0xFFE65100)),
                        center = Offset(plateX, plateY),
                        radius = 24.dp.toPx()
                    ),
                    radius = 24.dp.toPx(),
                    center = Offset(plateX, plateY)
                )

                // Campaign Camphor Flame in the middle of plate
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = Offset(plateX, plateY)
                )
                drawCircle(
                    color = Color(0xFFFF5722),
                    radius = 12.dp.toPx(),
                    center = Offset(plateX, plateY),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Display current progress / congratulations
        if (completeCirclesCount >= 3) {
            // Grand completion
            Card(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .shadow(12.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF9C4),
                    contentColor = Color(0xFF3E2723)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, Color(0xFFFFD700))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🎉 COMPLETE 🎉", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD84315))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "श्री गणेशाची कृपा सदैव तुमच्यावर राहो.",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFD84315),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "You have completed the auspicious daily Aarti circle. May Ganesha bless you with prosperity, peace, and wisdom.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            completeCirclesCount = 0
                            onAartiComplete()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315))
                    ) {
                        Text("Claim Aarti Blessing (+100 XP)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Instruction panel
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
                    .shadow(4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3E0)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🕯️", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Aarti Rotations: $completeCirclesCount / 3",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD84315)
                        )
                        Text(
                            text = if (isDragging) "Keep circling the camphor flame..." else "Place finger on the flame and drag in circles!",
                            fontSize = 11.sp,
                            color = Color(0xFF5D4037)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. UPGRADED JAP & CHANTING ROOM SCREEN
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeditationJapRoom(
    viewModel: DevotionalViewModel,
    isColorBlindMode: Boolean,
    isNightMode: Boolean,
    isLowBatteryMode: Boolean,
    mantraClaimed: Boolean
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Counts from VM
    val currentCount by viewModel.currentJapCount.collectAsState()
    val todayCount by viewModel.todayJapCount.collectAsState()
    val weeklyCount by viewModel.weeklyJapCount.collectAsState()
    val lifetimeCount by viewModel.lifetimeJapCount.collectAsState()

    val isVibration by viewModel.isVibrationEnabled.collectAsState()
    val isSound by viewModel.isSoundEnabled.collectAsState()
    val activeMantra by viewModel.activeMantra.collectAsState()
    val mantrasList by viewModel.allMantras.collectAsState()

    // Sub-screens under JAP
    var activeJapSubView by remember { mutableStateOf("MALA") } // MALA, MANTRAS, STATS, TIMER

    // Timers
    var meditationTimerSeconds by remember { mutableStateOf(0) }
    var isTimerActive by remember { mutableStateOf(false) }
    var selectedTimerMinutes by remember { mutableStateOf(5) }

    // Breathing guide pacing (0=Inhale, 1=Hold, 2=Exhale)
    var breathingPhase by remember { mutableStateOf(0) }
    var breathingText by remember { mutableStateOf("Inhale...") }

    // Custom animation values for Rudraksha scale
    var beadOffset by remember { mutableStateOf(0f) }
    var isBeadPressed by remember { mutableStateOf(false) }
    val beadScale by animateFloatAsState(
        targetValue = if (isBeadPressed) 0.88f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    // Breathing ring animation
    val breathingCircleScale by animateFloatAsState(
        targetValue = when (breathingPhase) {
            0 -> 1.5f // Expanded
            1 -> 1.5f // Held
            else -> 0.8f // Contracted
        },
        animationSpec = tween(
            durationMillis = when (breathingPhase) {
                0 -> 4000
                1 -> 2000
                else -> 4000
            },
            easing = LinearEasing
        )
    )

    // Mala logic
    val currentMalaProgress = currentCount % 108
    val roundsCount = currentCount / 108

    // Trigger breathing cycle loop
    LaunchedEffect(key1 = isTimerActive, key2 = breathingPhase) {
        if (isTimerActive) {
            when (breathingPhase) {
                0 -> {
                    breathingText = "Inhale deeply... 🌬️"
                    delay(4000)
                    breathingPhase = 1
                }
                1 -> {
                    breathingText = "Hold breath... 🧘"
                    delay(2000)
                    breathingPhase = 2
                }
                2 -> {
                    breathingText = "Exhale slowly... 🍃"
                    delay(4000)
                    breathingPhase = 0
                }
            }
        }
    }

    // Countdown Timer logic
    LaunchedEffect(isTimerActive) {
        if (isTimerActive) {
            meditationTimerSeconds = selectedTimerMinutes * 60
            while (meditationTimerSeconds > 0 && isTimerActive) {
                delay(1000)
                meditationTimerSeconds--
            }
            if (meditationTimerSeconds == 0) {
                isTimerActive = false
                viewModel.playConchSound()
                viewModel.playBellSound()
                Toast.makeText(context, "Meditation timer completed! Peace is within you. 🙏", Toast.LENGTH_LONG).show()
            }
        }
    }

    // GRAND MALA CELEBRATION DIALOG OVERLAY (108 chants milestone)
    var showCelebrationDialog by remember { mutableStateOf(false) }
    LaunchedEffect(currentCount) {
        if (currentCount > 0 && currentCount % 108 == 0) {
            showCelebrationDialog = true
            viewModel.playConchSound()
            viewModel.playBellSound()
        }
    }

    if (showCelebrationDialog) {
        AlertDialog(
            onDismissRequest = { showCelebrationDialog = false },
            title = {
                Text(
                    text = "🎉 Mala Completed 🎉",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD84315),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Congratulations!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE65100)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You have successfully completed one Mala (108 chants). May Lord Ganesha bless you with wisdom, happiness, and success.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🏆 Achievement Earned", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD84315))
                            Text(text = "108 Sacred Chants Completed", fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Reward: 🌸 Virtual Flower, 🥮 Modak, +250 XP", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCelebrationDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315))
                ) {
                    Text("Accept Divine Blessing", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNightMode) Color(0xFF160E1A) else Color(0xFFFFF7F0))
            .padding(16.dp)
    ) {
        // Mantra Selector header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ACTIVE MANTRA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD84315)
                )
                Text(
                    text = activeMantra?.text ?: "Chant Om (Default)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { activeJapSubView = "MANTRAS" },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFFFFF0E0))
            ) {
                Icon(
                    imageVector = Icons.Default.LibraryBooks,
                    contentDescription = "Select Mantra",
                    tint = Color(0xFFD84315)
                )
            }
        }

        // Inner Subtab Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val buttons = listOf(
                Pair("MALA", "Mala"),
                Pair("MANTRAS", "Library"),
                Pair("TIMER", "Timer"),
                Pair("STATS", "Stats")
            )
            buttons.forEach { (viewId, label) ->
                val isSelected = activeJapSubView == viewId
                Button(
                    onClick = { activeJapSubView = viewId },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFFD84315) else Color.White.copy(alpha = 0.5f),
                        contentColor = if (isSelected) Color.White else Color(0xFF3E2723)
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFD84315).copy(alpha = 0.2f)),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Main content depending on inner JAP subtab
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeJapSubView) {
                "MALA" -> {
                    // Upgraded 3D Rudraksha central bead
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Counters bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Completed Malas", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(text = "$roundsCount", fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Current Bead", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(text = "$currentMalaProgress / 108", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFFD84315))
                            }
                        }

                        // THE 3D RUDRAKSHA BEAD CANVAS (Central Interactive element)
                        Box(
                            modifier = Modifier
                                .size(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Ring tracker
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2, size.height / 2)
                                val radius = size.width / 2 - 16.dp.toPx()

                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.15f),
                                    radius = radius + 8.dp.toPx(),
                                    center = center
                                )

                                // Draw track progress
                                drawArc(
                                    color = Color(0xFFD84315),
                                    startAngle = -90f,
                                    sweepAngle = (currentMalaProgress * 360f / 108f),
                                    useCenter = false,
                                    style = Stroke(width = 4.dp.toPx()),
                                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                                    topLeft = Offset(center.x - radius, center.y - radius)
                                )
                            }

                            // Realistic Rudraksha Sphere
                            Canvas(
                                modifier = Modifier
                                    .size(140.dp)
                                    .scale(beadScale)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onPress = {
                                                isBeadPressed = true
                                                awaitRelease()
                                                isBeadPressed = false
                                            },
                                            onTap = {
                                                beadOffset += 24f
                                                viewModel.incrementJap(context)
                                            }
                                        )
                                    }
                                    .testTag("rudraksha_bead")
                            ) {
                                val center = Offset(size.width / 2, size.height / 2)
                                val radius = size.width / 2

                                // Underlying dark shadow
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
                                        center = center + Offset(0f, 12f),
                                        radius = radius
                                    ),
                                    radius = radius,
                                    center = center + Offset(0f, 12f)
                                )

                                // Glowing energy pulse
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFFFFD700).copy(alpha = 0.3f), Color.Transparent),
                                        center = center,
                                        radius = radius + 15.dp.toPx()
                                    ),
                                    radius = radius + 15.dp.toPx(),
                                    center = center
                                )

                                // Beautiful Natural Wood Gradient Sphere
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFFCC80), // Specular light highlight
                                            Color(0xFFE5A93C),
                                            Color(0xFF9E5C1B), // Golden Brown
                                            Color(0xFF5D320A), // Deep Walnut
                                            Color(0xFF2E1602)  // Dark shadow rim
                                        ),
                                        center = center - Offset(radius * 0.2f, radius * 0.2f),
                                        radius = radius
                                    ),
                                    radius = radius,
                                    center = center
                                )

                                // Natural multi-ridged segments representing real Rudraksha Mukhis
                                val ridgesCount = 6
                                for (i in 0 until ridgesCount) {
                                    val angleRad = Math.toRadians((i * 360.0 / ridgesCount) + beadOffset.toDouble())
                                    val startX = center.x + radius * 0.15f * cos(angleRad).toFloat()
                                    val startY = center.y + radius * 0.15f * sin(angleRad).toFloat()
                                    val endX = center.x + radius * 0.98f * cos(angleRad).toFloat()
                                    val endY = center.y + radius * 0.98f * sin(angleRad).toFloat()

                                    // Ridge line shadow
                                    drawLine(
                                        color = Color(0xFF1E0B00),
                                        start = Offset(startX, startY),
                                        end = Offset(endX, endY),
                                        strokeWidth = 5.dp.toPx()
                                    )
                                    // Ridge line highlight
                                    drawLine(
                                        color = Color(0xFFFFB74D).copy(alpha = 0.5f),
                                        start = Offset(startX + 2f, startY + 2f),
                                        end = Offset(endX + 2f, endY + 2f),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                }

                                // Central Sacred Ganesha/Om motif engraved inside
                                drawCircle(
                                    color = Color(0xFF2E1602).copy(alpha = 0.4f),
                                    radius = radius * 0.4f,
                                    center = center
                                )
                            }

                            // Overlay Om Text in center
                            Text(
                                text = "ॐ",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFF7EE).copy(alpha = 0.85f),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        // Sound/Vibration command deck
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { viewModel.toggleVibration() },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isVibration) Color(0xFFFFF0E0) else Color.White)
                            ) {
                                Icon(
                                    imageVector = if (isVibration) Icons.Default.Vibration else Icons.Default.Circle,
                                    contentDescription = "Vibrate Toggle",
                                    tint = if (isVibration) Color(0xFFD84315) else Color.LightGray
                                )
                            }

                            Button(
                                onClick = { viewModel.saveJapSession() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("save_session_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "Save")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Chants", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            IconButton(
                                onClick = { viewModel.toggleSound() },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSound) Color(0xFFFFF0E0) else Color.White)
                            ) {
                                Icon(
                                    imageVector = if (isSound) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                                    contentDescription = "Sound Toggle",
                                    tint = if (isSound) Color(0xFFD84315) else Color.LightGray
                                )
                            }
                        }
                    }
                }
                "MANTRAS" -> {
                    // Custom Mantras Library & Manager
                    MantraManagerView(viewModel = viewModel, mantras = mantrasList, activeMantra = activeMantra)
                }
                "TIMER" -> {
                    // Meditation breathing guide & timer
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceAround
                    ) {
                        Text(
                            text = if (isTimerActive) "Breath Timing Countdown" else "Select Meditation Minutes",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )

                        if (!isTimerActive) {
                            // Selector row
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                listOf(1, 3, 5, 10, 15).forEach { min ->
                                    val isSel = selectedTimerMinutes == min
                                    OutlinedButton(
                                        onClick = { selectedTimerMinutes = min },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isSel) Color(0xFFFFF0E0) else Color.Transparent
                                        ),
                                        border = BorderStroke(1.dp, if (isSel) Color(0xFFD84315) else Color.LightGray)
                                    ) {
                                        Text("$min Min", fontWeight = FontWeight.Bold, color = Color(0xFFD84315))
                                    }
                                }
                            }
                        } else {
                            // Active Breathing Ring & Timer text
                            val remMin = meditationTimerSeconds / 60
                            val remSec = meditationTimerSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", remMin, remSec),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFD84315)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Glowing breathing visualizer circle
                            Box(
                                modifier = Modifier.size(150.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .scale(breathingCircleScale)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFB74D).copy(alpha = 0.35f))
                                )
                                Text(
                                    text = breathingText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFD84315),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Play/Stop Action buttons
                        Button(
                            onClick = { isTimerActive = !isTimerActive },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTimerActive) Color.Red else Color(0xFFD84315)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isTimerActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = "Breathing timer play stop"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isTimerActive) "Stop Meditation" else "Begin Deep Meditation",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                "STATS" -> {
                    // Statistics bar chart and history overview
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Numeric indicators card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFD84315).copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "Today", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "$todayCount", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "Weekly", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "$weeklyCount", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "Lifetime", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "$lifetimeCount", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom bar chart rendering historical chants
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFD84315).copy(alpha = 0.12f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Weekly Activity Distribution",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD84315)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                                    val fakeDistribution = listOf(108, 0, 216, 54, 108, 324, todayCount.coerceAtLeast(108))
                                    val maxVal = fakeDistribution.maxOrNull()?.coerceAtLeast(1) ?: 100

                                    days.forEachIndexed { idx, day ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val valPct = fakeDistribution[idx].toFloat() / maxVal.toFloat()
                                            // Render bar
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight(0.75f * valPct)
                                                    .width(16.dp)
                                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(Color(0xFFD84315), Color(0xFFFFB300))
                                                        )
                                                    )
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = day, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Reset button
                        OutlinedButton(
                            onClick = { viewModel.clearJapHistory() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.2f))
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = "Clear")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Chants Logs Database")
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. MANTRA MANAGER MANAGER SUB-VIEW
// ==========================================
@Composable
fun MantraManagerView(
    viewModel: DevotionalViewModel,
    mantras: List<MantraEntity>,
    activeMantra: MantraEntity?
) {
    val context = LocalContext.current
    var isAddDialogOpen by remember { mutableStateOf(false) }
    var mantraInput by remember { mutableStateOf("") }
    var translationInput by remember { mutableStateOf("") }

    var searchQuery by remember { mutableStateOf("") }

    if (isAddDialogOpen) {
        AlertDialog(
            onDismissRequest = { isAddDialogOpen = false },
            title = { Text("Add Custom Mantra") },
            text = {
                Column {
                    OutlinedTextField(
                        value = mantraInput,
                        onValueChange = { mantraInput = it },
                        label = { Text("Mantra Sanskrit Text") },
                        placeholder = { Text("e.g. ॐ नमः शिवाय") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = translationInput,
                        onValueChange = { translationInput = it },
                        label = { Text("Translation / Meaning (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mantraInput.isNotEmpty()) {
                            viewModel.addMantra(mantraInput, translationInput)
                            mantraInput = ""
                            translationInput = ""
                            isAddDialogOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315))
                ) {
                    Text("Add Mantra")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddDialogOpen = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Add bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Mantras...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD84315),
                    unfocusedBorderColor = Color.LightGray
                ),
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = { isAddDialogOpen = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // List
        val filtered = mantras.filter { it.text.contains(searchQuery, ignoreCase = true) }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered) { mantra ->
                val isActive = activeMantra?.id == mantra.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) Color(0xFFFFF0E0) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isActive) Color(0xFFD84315) else Color.LightGray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectMantra(mantra) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mantra.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) Color(0xFFD84315) else Color(0xFF3E2723)
                            )

                            Row {
                                // Favorite toggle
                                IconButton(onClick = { viewModel.toggleMantraFavorite(mantra) }) {
                                    Icon(
                                        imageVector = if (mantra.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (mantra.isFavorite) Color.Red else Color.Gray
                                    )
                                }

                                // TTS speak button
                                IconButton(onClick = { viewModel.speakMantra(context, mantra.text) }) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Speak Pronunciation",
                                        tint = Color(0xFFD84315)
                                    )
                                }

                                // Custom delete option
                                if (mantra.isCustom) {
                                    IconButton(onClick = { viewModel.deleteMantra(mantra) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.Gray
                                        )
                                    }
                                }
                            }
                        }

                        if (mantra.translation.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mantra.translation,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. DEVOTIONAL JOURNEY DASHBOARD SCREEN
// ==========================================
@Composable
fun JourneyDashboard(
    viewModel: DevotionalViewModel,
    xp: Int,
    level: Int,
    streak: Int,
    points: Int,
    darshanClaimed: Boolean,
    aartiClaimed: Boolean,
    mantraClaimed: Boolean,
    quoteClaimed: Boolean
) {
    val levelName = viewModel.getLevelName(level)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. Level progress card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3E2723), contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "SPIRITUAL LEVEL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))
                            Text(text = levelName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFB300)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "$level", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // XP Bar
                    val nextLevelXP = when (level) {
                        1 -> 400
                        2 -> 1200
                        3 -> 2500
                        4 -> 4500
                        5 -> 7500
                        6 -> 11000
                        else -> 15000
                    }
                    val xpProgress = (xp.toFloat() / nextLevelXP.toFloat()).coerceIn(0f, 1f)

                    LinearProgressIndicator(
                        progress = xpProgress,
                        color = Color(0xFFFFB300),
                        trackColor = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "$xp / $nextLevelXP XP", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        Text(text = "Streak: $streak Days 🔥", fontSize = 11.sp, color = Color(0xFFFFB300), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Daily devotional checklist
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFD84315).copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Spiritual Checklist",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD84315)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val tasks = listOf(
                        Triple("Daily Temple Darshan Visit", darshanClaimed, "50 XP • Visited Gate"),
                        Triple("Auspicious Camphor Aarti", aartiClaimed, "100 XP • Circling Shrine"),
                        Triple("Mantra Chanting Session", mantraClaimed, "60 XP • 1 Mala/Tap"),
                        Triple("Read Daily Ganesha Quote", quoteClaimed, "30 XP • Home Quote")
                    )

                    tasks.forEach { (title, completed, xpStr) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.Circle,
                                contentDescription = "Checkbox",
                                tint = if (completed) Color.Green else Color.LightGray,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (completed) Color.Gray else Color.Black
                                )
                                Text(text = xpStr, fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                    }
                }
            }
        }

        // 3. Spiritual Milestone unlocks list
        item {
            Column {
                Text(
                    text = "Unlocked Sacred Milestone Rewards",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD84315),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val unlocks = listOf(
                    Triple("Level 2 Unlock", "Hibiscus Flower offering, Traditional Diya decoration", level >= 2),
                    Triple("Level 3 Unlock", "Continuous Marigold garlands, Gold temple bells sound", level >= 3),
                    Triple("Level 4 Unlock", "Special Sankashti festival lighting mode, Premium Aarti plate", level >= 4),
                    Triple("Level 5 Unlock", "Kailash Cosmic Background aura, Lotus flower offering", level >= 5),
                    Triple("Level 6 Unlock", "Siddhivinayak full shrine, Unlimited custom mantras", level >= 6)
                )

                unlocks.forEach { (unlTitle, desc, unlocked) ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) Color(0xFFFFF8E1) else Color.White.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) Color(0xFFFFD54F) else Color.LightGray.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = if (unlocked) "🔓" else "🔒", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = unlTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (unlocked) Color(0xFFD84315) else Color.Gray
                                )
                                Text(text = desc, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. HELPER SUB-COMPONENTS & LAYOUTS
// ==========================================
@Composable
fun FlowerGarlandHeader(isFestivalMode: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFB300), Color.Transparent)
                )
            ),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        val numGarls = if (isFestivalMode) 12 else 7
        repeat(numGarls) {
            Text(text = "🌸", fontSize = 12.sp)
            Text(text = "🔴", fontSize = 8.sp)
        }
    }
}

@Composable
fun TempleHeaderBar(
    viewModel: DevotionalViewModel,
    xp: Int,
    level: Int,
    streak: Int,
    points: Int,
    isNightMode: Boolean,
    isFestivalMode: Boolean,
    isLowBatteryMode: Boolean,
    isColorBlindMode: Boolean,
    onToggleNight: () -> Unit,
    onToggleFestival: () -> Unit,
    onToggleLowBattery: () -> Unit,
    onToggleColorBlind: () -> Unit,
    onExitTemple: () -> Unit,
    onOpenAmbientSettings: () -> Unit
) {
    val xpScale = remember { Animatable(1f) }
    LaunchedEffect(xp) {
        if (xp > 0) {
            xpScale.animateTo(1.25f, animationSpec = tween(150, easing = FastOutSlowInEasing))
            xpScale.animateTo(1.0f, animationSpec = tween(150, easing = FastOutSlowInEasing))
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isNightMode) Color(0xFF1B0F2A) else Color(0xFFFFF1E0)
        ),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            // Stats & Exit row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Exit button
                OutlinedButton(
                    onClick = onExitTemple,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFD84315)
                    ),
                    border = BorderStroke(1.dp, Color(0xFFD84315).copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Exit Mandir", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exit Mandir", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Level indicators
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Streak
                    Badge(containerColor = Color(0xFFD84315), contentColor = Color.White) {
                        Text(text = "$streak Day Streak 🔥", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Level
                    Badge(containerColor = Color(0xFFFFB300), contentColor = Color(0xFF3E2723)) {
                        Text(text = "Lvl $level", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // XP Counter Badge
                    Badge(
                        containerColor = Color(0xFF4CAF50),
                        contentColor = Color.White,
                        modifier = Modifier
                            .scale(xpScale.value)
                            .testTag("header_xp_badge")
                    ) {
                        Text(
                            text = "$xp XP",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Optimization toggles row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side: Temple Points indicators
                Text(
                    text = "Temple Points: $points 🏵️",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD84315)
                )

                // Right side: Optimization & accessibility configs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Low Battery Mode
                    TextButton(
                        onClick = onToggleLowBattery,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = if (isLowBatteryMode) "Battery Save ON" else "Save Battery",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLowBatteryMode) Color.Green else Color.Gray
                        )
                    }

                    // Color blind Mode
                    TextButton(
                        onClick = onToggleColorBlind,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = if (isColorBlindMode) "High Contrast ON" else "Contrast",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isColorBlindMode) Color(0xFFFF9800) else Color.Gray
                        )
                    }

                    // Ambient Audio settings button
                    TextButton(
                        onClick = onOpenAmbientSettings,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(28.dp).testTag("ambient_sound_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Ambient Sounds Settings",
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFFD84315)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sounds",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD84315)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EqualizerAnimation(isPlaying: Boolean, color: Color = Color(0xFFF57C00)) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val heightScale1 by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(450, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    } else {
        remember { mutableStateOf(0.2f) }
    }

    val heightScale2 by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(350, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    } else {
        remember { mutableStateOf(0.3f) }
    }

    val heightScale3 by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.15f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(
                animation = tween(500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    } else {
        remember { mutableStateOf(0.15f) }
    }

    val heightScale4 by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    } else {
        remember { mutableStateOf(0.25f) }
    }

    Row(
        modifier = Modifier.height(18.dp).width(24.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight(heightScale1).background(color, RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.weight(1f).fillMaxHeight(heightScale2).background(color, RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.weight(1f).fillMaxHeight(heightScale3).background(color, RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.weight(1f).fillMaxHeight(heightScale4).background(color, RoundedCornerShape(1.dp)))
    }
}

@Composable
fun GaneshaMantraPlayer(
    viewModel: DevotionalViewModel,
    onNavigateToContent: (String) -> Unit,
    currentDeity: DeityInfo,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showFullSheet by remember { mutableStateOf(false) }
    val isPlaying by MediaPlayerManager.isPlaying.collectAsState()
    val progress by MediaPlayerManager.currentProgress.collectAsState()
    val currentTimeText by MediaPlayerManager.currentTimeText.collectAsState()
    val durationText by MediaPlayerManager.durationText.collectAsState()
    val currentTrackTitle by MediaPlayerManager.currentTrackTitle.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    val mantraTracks = remember {
        listOf(
            DevotionalContent.items.first { it.id == "mantra_mool" },
            DevotionalContent.items.first { it.id == "aarti_sukhkarta" },
            DevotionalContent.items.first { it.id == "chalisa_ganesh" },
            DevotionalContent.items.first { it.id == "atharvashirsha_ganesh" }
        )
    }

    val activeIndex = remember(currentTrackTitle) {
        val idx = mantraTracks.indexOfFirst { it.title.equals(currentTrackTitle, ignoreCase = true) }
        if (idx != -1) idx else 0
    }

    val currentTrack = mantraTracks[activeIndex]

    val rotationTransition = rememberInfiniteTransition()
    val rotationAngle by if (isPlaying) {
        rotationTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val playerThemeColor = currentDeity.themeColor

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), clip = false)
            .testTag("ganesha_mantras_player"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) Color(0xFF1E1C24).copy(alpha = 0.72f) else Color(0xFFFCFDFD).copy(alpha = 0.72f)
        ),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = if (isDarkTheme) {
                    listOf(Color.White.copy(alpha = 0.22f), playerThemeColor.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f))
                } else {
                    listOf(Color.White.copy(alpha = 0.65f), playerThemeColor.copy(alpha = 0.35f), Color.White.copy(alpha = 0.2f))
                }
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Audiotrack,
                        contentDescription = "Music",
                        tint = playerThemeColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "DIVINE ${currentDeity.nameEn.uppercase()} PLAYER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = playerThemeColor,
                        letterSpacing = 1.2.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    EqualizerAnimation(isPlaying = isPlaying, color = playerThemeColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { showFullSheet = true },
                        modifier = Modifier.size(28.dp).testTag("expand_mantra_player_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = "Expand Full Player",
                            tint = playerThemeColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (showFullSheet) {
                GaneshaAudioPlayerBottomSheet(
                    onDismissRequest = { showFullSheet = false },
                    onNavigateToContent = { contentId ->
                        showFullSheet = false
                        onNavigateToContent(contentId)
                    },
                    isDarkTheme = isDarkTheme
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToContent(currentTrack.id) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .rotate(rotationAngle)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(playerThemeColor, playerThemeColor.copy(alpha = 0.7f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "ॐ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentTrack.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color(0xFF2C1910),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentTrack.subtitle,
                        fontSize = 11.sp,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.65f) else Color(0xFF5D4037),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { onNavigateToContent(currentTrack.id) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = "Read Verses",
                        tint = playerThemeColor.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentTimeText,
                    fontSize = 10.sp,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF5D4037)
                )

                Slider(
                    value = progress,
                    onValueChange = { MediaPlayerManager.seekTo(it) },
                    colors = SliderDefaults.colors(
                        thumbColor = playerThemeColor,
                        activeTrackColor = playerThemeColor,
                        inactiveTrackColor = playerThemeColor.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .testTag("mantra_player_slider")
                )

                Text(
                    text = durationText,
                    fontSize = 10.sp,
                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF5D4037)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val prevIndex = if (activeIndex - 1 < 0) mantraTracks.size - 1 else activeIndex - 1
                        val prevTrack = mantraTracks[prevIndex]
                        MediaPlayerManager.play(context, prevTrack.title)
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Mantra",
                        tint = playerThemeColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(playerThemeColor, playerThemeColor.copy(alpha = 0.7f))
                            )
                        )
                        .clickable {
                            if (isPlaying) {
                                MediaPlayerManager.pause()
                            } else {
                                MediaPlayerManager.play(context, currentTrack.title)
                            }
                        }
                        .testTag("mantra_player_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play or Pause",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(
                    onClick = {
                        val nextIndex = (activeIndex + 1) % mantraTracks.size
                        val nextTrack = mantraTracks[nextIndex]
                        MediaPlayerManager.play(context, nextTrack.title)
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Mantra",
                        tint = playerThemeColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
