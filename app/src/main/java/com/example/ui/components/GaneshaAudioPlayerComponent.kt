package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.MediaPlayerManager
import com.example.data.ContentItem
import com.example.data.DevotionalContent

// Primary Ganesha Devotional Audio Playlist
val ganeshaDevotionalQueue = listOf(
    DevotionalContent.items.first { it.id == "aarti_sukhkarta" },
    DevotionalContent.items.first { it.id == "mantra_mool" },
    DevotionalContent.items.first { it.id == "chalisa_ganesh" },
    DevotionalContent.items.first { it.id == "stotra_sankat" },
    DevotionalContent.items.first { it.id == "atharvashirsha_ganesh" }
)

/**
 * Reusable Floating Media Control Dock
 * Combines a floating mini-player bar and a full expandable BottomSheet player.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GaneshaMediaControlDock(
    onNavigateToContent: (String) -> Unit,
    isDarkTheme: Boolean = true,
    modifier: Modifier = Modifier
) {
    var showFullSheet by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        // Floating Mini Player Bar
        GaneshaFloatingMiniPlayer(
            onExpandPlayer = { showFullSheet = true },
            onNavigateToContent = onNavigateToContent,
            isDarkTheme = isDarkTheme
        )

        // Full Expandable Player BottomSheet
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
    }
}

/**
 * Reusable Compact Floating Mini Player Bar
 */
@Composable
fun GaneshaFloatingMiniPlayer(
    onExpandPlayer: () -> Unit,
    onNavigateToContent: (String) -> Unit,
    isDarkTheme: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPlaying by MediaPlayerManager.isPlaying.collectAsState()
    val progress by MediaPlayerManager.currentProgress.collectAsState()
    val currentTrackTitle by MediaPlayerManager.currentTrackTitle.collectAsState()

    val currentTrack = remember(currentTrackTitle) {
        ganeshaDevotionalQueue.firstOrNull { it.title.equals(currentTrackTitle, ignoreCase = true) }
            ?: ganeshaDevotionalQueue[0]
    }

    val themeOrange = Color(0xFFD84315)
    val goldAccent = Color(0xFFFFD700)

    val rotationTransition = rememberInfiniteTransition(label = "MiniPlayerRotation")
    val rotationAngle by if (isPlaying) {
        rotationTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "Angle"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), clip = false)
            .clickable { onExpandPlayer() }
            .testTag("ganesha_mini_player_bar"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) Color(0xFF1E1A22).copy(alpha = 0.95f) else Color(0xFFFFF8E1).copy(alpha = 0.96f)
        ),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(themeOrange, goldAccent, themeOrange)
            )
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Spinning ॐ Badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .rotate(rotationAngle)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(themeOrange, Color(0xFFF57C00))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ॐ",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Track Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = currentTrack.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color(0xFF3E2723),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${currentTrack.category} • ${currentTrack.subtitle}",
                        fontSize = 10.sp,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.65f) else Color(0xFF5D4037),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Audio Equalizer Visualizer
                EqualizerMiniVisualizer(isPlaying = isPlaying, color = goldAccent)

                Spacer(modifier = Modifier.width(8.dp))

                // Quick Play/Pause
                IconButton(
                    onClick = {
                        MediaPlayerManager.togglePlayPause(context, currentTrack.title)
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("mini_player_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                        contentDescription = if (isPlaying) "Pause Audio" else "Play Audio",
                        tint = themeOrange,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Expand BottomSheet Icon
                IconButton(
                    onClick = onExpandPlayer,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("mini_player_expand_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expand Audio Controls",
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF5D4037)
                    )
                }
            }

            // Slim Bottom Progress Indicator
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = themeOrange,
                trackColor = themeOrange.copy(alpha = 0.15f)
            )
        }
    }
}

/**
 * Reusable Full BottomSheet Media Control Component
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GaneshaAudioPlayerBottomSheet(
    onDismissRequest: () -> Unit,
    onNavigateToContent: (String) -> Unit,
    isDarkTheme: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPlaying by MediaPlayerManager.isPlaying.collectAsState()
    val progress by MediaPlayerManager.currentProgress.collectAsState()
    val currentTimeText by MediaPlayerManager.currentTimeText.collectAsState()
    val durationText by MediaPlayerManager.durationText.collectAsState()
    val currentTrackTitle by MediaPlayerManager.currentTrackTitle.collectAsState()
    val isLooping by MediaPlayerManager.isLooping.collectAsState()
    val sleepTimerMinutes by MediaPlayerManager.sleepTimerMinutes.collectAsState()

    var showTimerMenu by remember { mutableStateOf(false) }

    val activeIndex = remember(currentTrackTitle) {
        val idx = ganeshaDevotionalQueue.indexOfFirst { it.title.equals(currentTrackTitle, ignoreCase = true) }
        if (idx != -1) idx else 0
    }
    val currentTrack = ganeshaDevotionalQueue[activeIndex]

    val themeOrange = Color(0xFFD84315)
    val goldAccent = Color(0xFFFFD700)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = if (isDarkTheme) Color(0xFF161219) else Color(0xFFFFFDF5),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = goldAccent.copy(alpha = 0.8f)
            )
        },
        modifier = modifier.testTag("ganesha_audio_player_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Audiotrack,
                        contentDescription = null,
                        tint = themeOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GANESHA AUDIO PLAYER",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeOrange,
                        letterSpacing = 1.5.sp
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Sheet",
                        tint = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF3E2723)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Hero Rotating ॐ Badge
            val rotationTransition = rememberInfiniteTransition(label = "SheetRotation")
            val rotationAngle by if (isPlaying) {
                rotationTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(14000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "Angle"
                )
            } else {
                remember { mutableStateOf(0f) }
            }

            Box(
                modifier = Modifier
                    .size(130.dp)
                    .shadow(16.dp, CircleShape, clip = false)
                    .rotate(rotationAngle)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(goldAccent, themeOrange, Color(0xFF8D6E63))
                        )
                    )
                    .border(3.dp, goldAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ॐ",
                    color = Color.White,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Track Category Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = themeOrange.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, themeOrange.copy(alpha = 0.3f))
            ) {
                Text(
                    text = "🌸 ${currentTrack.category.uppercase()} 🌸",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeOrange,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Track Title and Subtitle
            Text(
                text = currentTrack.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color(0xFF2C1910),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = currentTrack.subtitle,
                fontSize = 12.sp,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF5D4037),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Time & Seek Slider Controls
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = progress,
                    onValueChange = { MediaPlayerManager.seekTo(it) },
                    colors = SliderDefaults.colors(
                        thumbColor = themeOrange,
                        activeTrackColor = themeOrange,
                        inactiveTrackColor = themeOrange.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("media_seek_slider")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentTimeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF5D4037)
                    )
                    Text(
                        text = durationText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF5D4037)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Media Playback Controls Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Loop Toggle
                IconButton(
                    onClick = { MediaPlayerManager.toggleLoop() },
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("player_loop_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isLooping) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "Toggle Repeat",
                        tint = if (isLooping) themeOrange else if (isDarkTheme) Color.White.copy(alpha = 0.5f) else Color.Gray
                    )
                }

                // Rewind 10 seconds
                IconButton(
                    onClick = { MediaPlayerManager.seekByOffset(-10000L) },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("player_rewind_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay10,
                        contentDescription = "Rewind 10 seconds",
                        tint = themeOrange,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Skip Previous
                IconButton(
                    onClick = {
                        val prevIdx = if (activeIndex - 1 < 0) ganeshaDevotionalQueue.size - 1 else activeIndex - 1
                        val prevTrack = ganeshaDevotionalQueue[prevIdx]
                        MediaPlayerManager.playTrack(context, prevTrack.id, prevTrack.title)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Track",
                        tint = themeOrange,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Primary Play/Pause Button
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(themeOrange, Color(0xFFF57C00))
                            )
                        )
                        .clickable {
                            MediaPlayerManager.togglePlayPause(context, currentTrack.title)
                        }
                        .testTag("player_main_play_pause_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Skip Next
                IconButton(
                    onClick = {
                        val nextIdx = (activeIndex + 1) % ganeshaDevotionalQueue.size
                        val nextTrack = ganeshaDevotionalQueue[nextIdx]
                        MediaPlayerManager.playTrack(context, nextTrack.id, nextTrack.title)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Track",
                        tint = themeOrange,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Forward 10 seconds
                IconButton(
                    onClick = { MediaPlayerManager.seekByOffset(10000L) },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("player_forward_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Forward10,
                        contentDescription = "Forward 10 seconds",
                        tint = themeOrange,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Secondary Controls: Sleep Timer & View Lyrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sleep Timer Selector Button
                Box {
                    OutlinedButton(
                        onClick = { showTimerMenu = true },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (sleepTimerMinutes != null) themeOrange else Color.Gray.copy(alpha = 0.4f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (sleepTimerMinutes != null) themeOrange.copy(alpha = 0.12f) else Color.Transparent
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Sleep Timer",
                            tint = if (sleepTimerMinutes != null) themeOrange else if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF3E2723),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (sleepTimerMinutes != null) "Timer: ${sleepTimerMinutes}m" else "Sleep Timer",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sleepTimerMinutes != null) themeOrange else if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF3E2723)
                        )
                    }

                    DropdownMenu(
                        expanded = showTimerMenu,
                        onDismissRequest = { showTimerMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Turn Off Timer") },
                            onClick = {
                                MediaPlayerManager.setSleepTimer(null)
                                showTimerMenu = false
                            }
                        )
                        listOf(5, 15, 30, 45, 60).forEach { mins ->
                            DropdownMenuItem(
                                text = { Text("$mins Minutes") },
                                onClick = {
                                    MediaPlayerManager.setSleepTimer(mins)
                                    showTimerMenu = false
                                    Toast.makeText(context, "Sleep timer set for $mins mins", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                // View Verses & Lyrics Button
                Button(
                    onClick = { onNavigateToContent(currentTrack.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeOrange.copy(alpha = 0.15f),
                        contentColor = themeOrange
                    ),
                    border = BorderStroke(1.dp, themeOrange.copy(alpha = 0.3f))
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Read Verses",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Read Lyrics",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Playlist Queue Section
            Text(
                text = "GANESHA DEVOTIONAL PLAYLIST",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = goldAccent,
                letterSpacing = 1.2.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ganeshaDevotionalQueue.forEachIndexed { index, item ->
                    val isCurrent = item.id == currentTrack.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                MediaPlayerManager.playTrack(context, item.id, item.title)
                            }
                            .testTag("queue_item_${item.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) {
                                themeOrange.copy(alpha = 0.2f)
                            } else {
                                if (isDarkTheme) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.03f)
                            }
                        ),
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = if (isCurrent) themeOrange else Color.Gray.copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrent) themeOrange else themeOrange.copy(alpha = 0.15f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCurrent && isPlaying) {
                                    EqualizerMiniVisualizer(isPlaying = true, color = Color.White)
                                } else {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) Color.White else themeOrange
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCurrent) themeOrange else if (isDarkTheme) Color.White else Color(0xFF3E2723),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.category} • ${item.subtitle}",
                                    fontSize = 11.sp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF5D4037),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Playing",
                                    tint = themeOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun EqualizerMiniVisualizer(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "EqualizerMini")

    val bar1Height by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(400, easing = LinearOutSlowInEasing), RepeatMode.Reverse),
            label = "Bar1"
        )
    } else {
        remember { mutableStateOf(0.3f) }
    }

    val bar2Height by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.8f,
            targetValue = 0.2f,
            animationSpec = infiniteRepeatable(tween(550, easing = LinearOutSlowInEasing), RepeatMode.Reverse),
            label = "Bar2"
        )
    } else {
        remember { mutableStateOf(0.2f) }
    }

    val bar3Height by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(350, easing = LinearOutSlowInEasing), RepeatMode.Reverse),
            label = "Bar3"
        )
    } else {
        remember { mutableStateOf(0.4f) }
    }

    Row(
        modifier = modifier
            .width(18.dp)
            .height(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight(bar1Height)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight(bar2Height)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight(bar3Height)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
    }
}
