package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.MediaPlayerManager
import com.example.ui.components.GaneshaMediaControlDock
import com.example.data.ContentItem
import com.example.ui.viewmodel.DevotionalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentScreen(
    viewModel: DevotionalViewModel,
    contentId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Find content item
    val contentItem = remember(contentId) {
        com.example.data.DevotionalContent.items.find { it.id == contentId }
    }

    if (contentItem == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Content not found")
        }
        return
    }

    // Screen-specific state
    val isFavorite by viewModel.isFavorite(contentItem.id).collectAsState(initial = false)
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsState()
    val isAppDarkTheme by viewModel.isDarkTheme.collectAsState()

    var languageMode by remember { mutableStateOf("both") } // "both", "sanskrit", "english"
    var readingTheme by remember { mutableStateOf("default") } // "default", "sepia", "dark"

    // Resolve colors based on reading theme
    val readerBgColor = when (readingTheme) {
        "sepia" -> Color(0xFFF4ECD8)
        "dark" -> Color(0xFF121212)
        else -> if (isAppDarkTheme) MaterialTheme.colorScheme.background else Color(0xFFFCFDFD)
    }

    val cardBgColor = when (readingTheme) {
        "sepia" -> Color(0xFFFAF0DD)
        "dark" -> Color(0xFF1E1E1E)
        else -> MaterialTheme.colorScheme.surface
    }

    val primaryTextColor = when (readingTheme) {
        "sepia" -> Color(0xFF4E342E)
        "dark" -> Color(0xFFE0E0E0)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val secondaryTextColor = when (readingTheme) {
        "sepia" -> Color(0xFF795548)
        "dark" -> Color(0xFFB0B0B0)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    // Scroll state
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = readerBgColor,
        topBar = {
            TopAppBar(
                title = { Text(contentItem.category, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                    }
                },
                actions = {
                    // 1. Language Toggle (Both, Sanskrit, English)
                    IconButton(
                        onClick = {
                            languageMode = when (languageMode) {
                                "both" -> "sanskrit"
                                "sanskrit" -> "english"
                                else -> "both"
                            }
                            val modeName = when (languageMode) {
                                "sanskrit" -> "Sanskrit Only"
                                "english" -> "English Only"
                                else -> "Sanskrit & English"
                            }
                            Toast.makeText(context, "Reading: $modeName", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("top_language_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Switch language",
                            tint = if (languageMode != "both") Color(0xFFF57C00) else primaryTextColor
                        )
                    }

                    // 2. Reading Light Toggle (Default, Sepia, Dark)
                    IconButton(
                        onClick = {
                            readingTheme = when (readingTheme) {
                                "default" -> "sepia"
                                "sepia" -> "dark"
                                else -> "default"
                            }
                            val themeName = when (readingTheme) {
                                "sepia" -> "Sepia (Eye Relax)"
                                "dark" -> "Night Mode"
                                else -> "Default Theme"
                            }
                            Toast.makeText(context, "Reading Light: $themeName", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("top_reading_light_toggle")
                    ) {
                        Icon(
                            imageVector = when (readingTheme) {
                                "sepia" -> Icons.Default.Book
                                "dark" -> Icons.Default.NightsStay
                                else -> Icons.Default.LightMode
                            },
                            contentDescription = "Reading Light Mode",
                            tint = if (readingTheme == "sepia") Color(0xFF8D6E63) else if (readingTheme == "dark") Color(0xFFFFB74D) else primaryTextColor
                        )
                    }

                    // 3. Font Size Scale Button
                    IconButton(
                        onClick = {
                            val nextSize = when (fontSizeMultiplier) {
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                else -> 1.0f
                            }
                            viewModel.setFontSize(nextSize)
                        },
                        modifier = Modifier.testTag("top_font_scale_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = "Font size multiplier",
                            tint = if (fontSizeMultiplier > 1.0f) Color(0xFFF57C00) else primaryTextColor
                        )
                    }

                    // 4. Share Button
                    IconButton(
                        onClick = {
                            val shareIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, contentItem.title)
                                putExtra(android.content.Intent.EXTRA_TEXT, "Read ${contentItem.title} - ${contentItem.subtitle} on Shree Ganesh All in One app!")
                            }
                            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Ganesha Prayers"))
                        },
                        modifier = Modifier.testTag("top_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share text",
                            tint = primaryTextColor
                        )
                    }

                    // 5. Favorite Toggle Button
                    IconButton(
                        onClick = {
                            viewModel.toggleFavorite(
                                contentItem.id,
                                contentItem.category,
                                contentItem.title,
                                contentItem.subtitle
                            )
                        },
                        modifier = Modifier.testTag("favorite_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite toggle",
                            tint = if (isFavorite) Color.Red else primaryTextColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = readerBgColor,
                    titleContentColor = primaryTextColor,
                    navigationIconContentColor = primaryTextColor,
                    actionIconContentColor = primaryTextColor
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Lyrics & Content Area (Scrollable)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Artwork Frame
                Card(
                    modifier = Modifier
                        .size(160.dp)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.15f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_app_icon),
                        contentDescription = "Ganesha avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Text(
                    text = contentItem.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFF57C00),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = contentItem.subtitle,
                    fontSize = 13.sp,
                    color = secondaryTextColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                // Main Reading Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = cardBgColor
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        if (languageMode == "both" || languageMode == "sanskrit") {
                            Text(
                                text = "SACRED VERSES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57C00),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = contentItem.lyrics,
                                fontSize = (16 * fontSizeMultiplier).sp,
                                lineHeight = (24 * fontSizeMultiplier).sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryTextColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (languageMode == "both") {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 16.dp),
                                color = Color(0xFFF57C00).copy(alpha = 0.08f)
                            )
                        }

                        if (languageMode == "both" || languageMode == "english") {
                            Text(
                                text = "ENGLISH TRANSLATION & SIGNIFICANCE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57C00),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = contentItem.translation,
                                fontSize = (14 * fontSizeMultiplier).sp,
                                lineHeight = (20 * fontSizeMultiplier).sp,
                                color = secondaryTextColor,
                                textAlign = TextAlign.Justify,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Dockable Ganesha Audio Player for listening while reading
            GaneshaMediaControlDock(
                onNavigateToContent = { id ->
                    if (id != contentItem.id) {
                        onBack()
                    }
                },
                isDarkTheme = readingTheme == "dark"
            )

            // Adaptive AdMob Banner anchored at the bottom of the screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF0E0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Adaptive AdMob Banner • Google Policy Compliant",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF57C00),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
