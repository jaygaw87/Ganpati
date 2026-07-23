package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.viewmodel.DevotionalViewModel

@Composable
fun SettingsScreen(viewModel: DevotionalViewModel) {
    val context = LocalContext.current
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsState()
    val language by viewModel.language.collectAsState()
    val isReminderEnabled by viewModel.isReminderEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // App header title (Localized)
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = stringResource(R.string.title_app_config_header),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF57C00),
                letterSpacing = 1.5.sp
            )
            Text(
                text = stringResource(R.string.title_settings_screen),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.desc_settings_screen),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Theme and Fonts Group Header
        Text(
            text = stringResource(R.string.title_display_appearance),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF57C00),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.12f))
        ) {
            Column {
                // Theme Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFF0E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = "Theme Icon",
                                tint = Color(0xFFF57C00)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(stringResource(R.string.settings_dark_mode), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(stringResource(R.string.settings_dark_mode_desc), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { viewModel.toggleTheme() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFF57C00)
                        ),
                        modifier = Modifier.testTag("theme_switch")
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF57C00).copy(alpha = 0.08f))

                // Modern 3-Way Language Selector Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFF0E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language Icon",
                                tint = Color(0xFFF57C00)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(stringResource(R.string.settings_language), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = language,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Segmented selection cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val languagesList = listOf(
                            Pair("en", "English"),
                            Pair("hi", "हिन्दी"),
                            Pair("mr", "मराठी")
                        )
                        languagesList.forEach { (langCode, displayName) ->
                            val isSelected = when (langCode) {
                                "en" -> language.startsWith("English")
                                "hi" -> language.startsWith("Hindi")
                                "mr" -> language.startsWith("Marathi")
                                else -> false
                            }
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable { viewModel.setLanguage(langCode) }
                                    .testTag("lang_select_$langCode"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFF57C00) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.15f))
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = displayName,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF57C00).copy(alpha = 0.08f))

                // Font Size Adjuster Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFF0E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "Fonts Icon",
                                tint = Color(0xFFF57C00)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(stringResource(R.string.title_lyrics_font_scaling), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = stringResource(R.string.desc_lyrics_font_scaling, String.format("%.2f", fontSizeMultiplier)),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { viewModel.setFontSize(1.0f) }) {
                            Text("1x", fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (fontSizeMultiplier == 1.0f) Color(0xFFF57C00) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.setFontSize(1.25f) }) {
                            Text("1.2x", fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (fontSizeMultiplier == 1.25f) Color(0xFFF57C00) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.setFontSize(1.5f) }) {
                            Text("1.5x", fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (fontSizeMultiplier == 1.5f) Color(0xFFF57C00) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Daily Reminder Group
        Text(
            text = stringResource(R.string.title_alarm_devotional_reminders),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF57C00),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.12f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "Alarm Icon",
                            tint = Color(0xFFF57C00)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(stringResource(R.string.title_daily_puja_reminder), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(stringResource(R.string.desc_daily_puja_reminder), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(
                    checked = isReminderEnabled,
                    onCheckedChange = {
                        viewModel.setReminderEnabled(it)
                        if (it) {
                            Toast.makeText(context, "Daily 'Ganesha Mantra of the Day' reminder scheduled for 06:00 AM", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Daily 'Ganesha Mantra of the Day' reminder cancelled", Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFF57C00)
                    ),
                    modifier = Modifier.testTag("workmanager_reminder_switch")
                )
            }
        }

        // About & Legal Group
        Text(
            text = stringResource(R.string.title_support_info),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF57C00),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.12f))
        ) {
            Column {
                // Rate App Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val rateIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
                            try {
                                context.startActivity(rateIntent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Market link failed. Opening browser instead.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Star", tint = Color(0xFFF57C00))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(stringResource(R.string.title_rate_app), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF57C00).copy(alpha = 0.08f))

                // Share App Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Download Shree Ganesh All in One app to read Aartis, chant Jap counts with digital Mala and customize divine wallpapers! https://play.google.com/store/apps/details?id=${context.packageName}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share App"))
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFFF57C00))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(stringResource(R.string.title_share_app), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF57C00).copy(alpha = 0.08f))

                // Privacy Policy Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ganesha-allinone-privacy.example.com"))
                            context.startActivity(browserIntent)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Security, contentDescription = "Security", tint = Color(0xFFF57C00))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(stringResource(R.string.title_privacy_policy), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // App Meta Card
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.app_meta_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 80.dp)
        )
    }
}
