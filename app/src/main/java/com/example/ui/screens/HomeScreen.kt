package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.rotate
import com.example.audio.MediaPlayerManager
import com.example.data.ContentItem
import com.example.data.DevotionalContent
import com.example.ui.viewmodel.DevotionalViewModel
import java.util.Calendar
import android.widget.Toast

// Feature Item Definition
data class FeatureGridItem(
    val title: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val route: String
)

data class ReminderTimeOption(
    val title: String,
    val description: String,
    val hour: Int,
    val minute: Int
)

private fun formatTimeAmPm(hour: Int, minute: Int): String {
    val amPm = if (hour >= 12) "PM" else "AM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format("%02d:%02d %s", displayHour, minute, amPm)
}

private fun getRemainingTimeText(hour: Int, minute: Int): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (target.before(now)) {
        target.add(Calendar.DAY_OF_YEAR, 1)
    }
    val diffMillis = target.timeInMillis - now.timeInMillis
    val diffHours = diffMillis / (1000 * 60 * 60)
    val diffMinutes = (diffMillis % (1000 * 60 * 60)) / (1000 * 60)
    
    return when {
        diffHours > 0 -> "In $diffHours hrs $diffMinutes mins"
        else -> "In $diffMinutes mins"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: DevotionalViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToContent: (String) -> Unit
) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val todayJapCount by viewModel.todayJapCount.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    var showReminderDialog by remember { mutableStateOf(false) }
    val isReminderEnabled by viewModel.isReminderEnabled.collectAsState()
    val reminderHour by viewModel.reminderHour.collectAsState()
    val reminderMinute by viewModel.reminderMinute.collectAsState()

    // Quotes list
    val quotes = listOf(
        "\"When Lord Ganesha is your guide, obstacles transform into pathways of success.\"",
        "\"May Shree Ganesh bestow wisdom, purity of thought, and peace in your heart.\"",
        "\"Siddhivinayak represents the ultimate power of truth and direct divine action.\"",
        "\"Chant Om Gan Ganapataye Namah daily to cleanse your mind of all negativity.\""
    )
    val activeQuote = remember { quotes[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.size] }

    // Ganesha Mantra of the Day Daily Reminder Opt-in / custom time settings Dialog
    if (showReminderDialog) {
        var selectedHour by remember { mutableStateOf(reminderHour) }
        var selectedMinute by remember { mutableStateOf(reminderMinute) }

        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = Color(0xFFF57C00)
                    )
                    Text(
                        text = "Mantra Daily Reminder",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Active Reminder status and main toggle switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Notification",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isReminderEnabled) "Currently Scheduled" else "Turned Off",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isReminderEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.setReminderEnabled(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFFF57C00)
                            )
                        )
                    }

                    // Show currently set time with remaining time
                    if (isReminderEnabled) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF57C00).copy(alpha = 0.08f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "CURRENTLY SET TIME",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF57C00),
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatTimeAmPm(reminderHour, reminderMinute),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFF57C00)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = getRemainingTimeText(reminderHour, reminderMinute),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Select Timing options header
                    Text(
                        text = "CHOOSE A SACRED TIMING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57C00),
                        letterSpacing = 1.sp
                    )

                    // List of predefined timings with calculated remaining time
                    val timingOptions = listOf(
                        ReminderTimeOption("Pratah Puja (Dawn)", "Sacred morning invocation", 6, 0),
                        ReminderTimeOption("Madhyanha (Noon)", "Midday blessing", 12, 0),
                        ReminderTimeOption("Pradosh (Twilight)", "Sunset mantra chanting", 18, 0),
                        ReminderTimeOption("Nishita (Night)", "Evening peace & gratitude", 21, 0)
                    )

                    timingOptions.forEach { option ->
                        val isSelected = option.hour == selectedHour && option.minute == selectedMinute
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Color(0xFFF57C00).copy(alpha = 0.12f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFFF57C00).copy(alpha = 0.4f)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedHour = option.hour
                                    selectedMinute = option.minute
                                    viewModel.updateReminderTime(option.hour, option.minute)
                                    if (!isReminderEnabled) {
                                        viewModel.setReminderEnabled(true)
                                    }
                                    Toast.makeText(context, "Reminder set to ${formatTimeAmPm(option.hour, option.minute)}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedHour = option.hour
                                    selectedMinute = option.minute
                                    viewModel.updateReminderTime(option.hour, option.minute)
                                    if (!isReminderEnabled) {
                                        viewModel.setReminderEnabled(true)
                                    }
                                    Toast.makeText(context, "Reminder set to ${formatTimeAmPm(option.hour, option.minute)}", Toast.LENGTH_SHORT).show()
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color(0xFFF57C00)
                                ),
                                modifier = Modifier.scale(0.85f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = option.description,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatTimeAmPm(option.hour, option.minute),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFF57C00)
                                )
                                Text(
                                    text = getRemainingTimeText(option.hour, option.minute),
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Custom time selector
                    Text(
                        text = "SET A CUSTOM TIME",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57C00),
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hour selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    selectedHour = if (selectedHour == 0) 23 else selectedHour - 1
                                    viewModel.updateReminderTime(selectedHour, selectedMinute)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease Hour", tint = Color(0xFFF57C00))
                            }
                            Text(
                                text = String.format("%02d", selectedHour),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = {
                                    selectedHour = if (selectedHour == 23) 0 else selectedHour + 1
                                    viewModel.updateReminderTime(selectedHour, selectedMinute)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase Hour", tint = Color(0xFFF57C00))
                            }
                            Text("hr", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        // Minute selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    selectedMinute = if (selectedMinute == 0) 55 else (selectedMinute - 5) / 5 * 5
                                    if (selectedMinute < 0) selectedMinute = 55
                                    viewModel.updateReminderTime(selectedHour, selectedMinute)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease Minute", tint = Color(0xFFF57C00))
                            }
                            Text(
                                text = String.format("%02d", selectedMinute),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = {
                                    selectedMinute = if (selectedMinute >= 55) 0 else (selectedMinute + 5) / 5 * 5
                                    viewModel.updateReminderTime(selectedHour, selectedMinute)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase Minute", tint = Color(0xFFF57C00))
                            }
                            Text("min", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        // Button to save / toggle custom
                        Button(
                            onClick = {
                                viewModel.updateReminderTime(selectedHour, selectedMinute)
                                if (!isReminderEnabled) {
                                    viewModel.setReminderEnabled(true)
                                }
                                Toast.makeText(context, "Custom reminder set for ${formatTimeAmPm(selectedHour, selectedMinute)}", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF57C00)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Apply", fontSize = 11.sp, color = Color.White)
                        }
                    }

                    Text(
                        text = "Selected Time: ${formatTimeAmPm(selectedHour, selectedMinute)} (${getRemainingTimeText(selectedHour, selectedMinute)})",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showReminderDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFF57C00))
                ) {
                    Text("Dismiss", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_column"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // 1. App Bar Header (Professional Polish Style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SHREE GANESH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57C00), // Primary Saffron
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "All in One",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Control Row on Right of Top Bar (Chant, Reminder, Theme Toggle)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chanting Button (TouchApp / Mandir icon)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF57C00).copy(alpha = 0.12f))
                            .clickable { onNavigateToRoute("jap") }
                            .testTag("top_chant_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Start Chanting",
                            tint = Color(0xFFF57C00),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Reminder Settings Button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF57C00).copy(alpha = 0.12f))
                            .clickable { showReminderDialog = true }
                            .testTag("top_reminder_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isReminderEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                            contentDescription = "Mantra Reminder",
                            tint = Color(0xFFF57C00),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Ganesha Theme Motif Avatar
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFF57C00), Color(0xFFFFB300))
                                )
                            )
                            .clickable { viewModel.toggleTheme() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ॐ",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Premium Hero Banner (Today's Tithi)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFF57C00), Color(0xFFFF9800))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TODAY'S TITHI",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            imageVector = Icons.Default.Brightness4,
                            contentDescription = "Tithi Moon",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Shukla Paksha Chaturthi",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "\"Vakratunda Mahakaya, Surya Koti Samaprabha, Nirvighnam Kuru Me Deva, Sarva-Karyeshu Sarvada\"",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 18.sp
                    )
                }
            }
        }



        // 3. Search Bar Block
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { 
                    Text(
                        text = "Search Aarti, Mantras, Chalisa...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    ) 
                },
                leadingIcon = { 
                    Icon(
                        imageVector = Icons.Default.Search, 
                        contentDescription = "Search",
                        tint = Color(0xFFF57C00)
                    ) 
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (isDarkTheme) Color(0xFF1E1A18) else Color(0xFFFFF9F3),
                    unfocusedContainerColor = if (isDarkTheme) Color(0xFF161413) else Color(0xFFFFFBF5),
                    focusedBorderColor = Color(0xFFF57C00),
                    unfocusedBorderColor = Color(0xFFF57C00).copy(alpha = 0.2f),
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("global_search_bar")
            )
        }

        // 4. Conditional Search Results List
        if (searchQuery.isNotEmpty()) {
            val filteredItems = DevotionalContent.items.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.lyrics.contains(searchQuery, ignoreCase = true)
            }
            if (filteredItems.isEmpty()) {
                item {
                    Text(
                        text = "No devotional content found for '$searchQuery'",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(filteredItems.size) { index ->
                    val match = filteredItems[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clickable { onNavigateToContent(match.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Content icon",
                                tint = Color(0xFFF57C00),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = match.title,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = match.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFF57C00)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // 6. Main Features Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Main Features",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "View All",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.clickable { onNavigateToRoute("explore") }
                    )
                }
            }

            // 7. Feature Grid Implementation
            item {
                val gridItems = listOf(
                    FeatureGridItem("Ganesh Aarti", Icons.Default.MusicNote, Color(0xFFF57C00), Color(0xFFFF9800), "content/aarti_sukhkarta"),
                    FeatureGridItem("Ganesh Mantra", Icons.Default.Audiotrack, Color(0xFFF57C00), Color(0xFFFF9800), "content/mantra_mool"),
                    FeatureGridItem("Ganesh Chalisa", Icons.Default.AutoStories, Color(0xFFF57C00), Color(0xFFFF9800), "content/chalisa_ganesh"),
                    FeatureGridItem("Ganesh Katha", Icons.Default.MenuBook, Color(0xFFF57C00), Color(0xFFFF9800), "content/katha_wisdom"),
                    FeatureGridItem("Ganesh Stotra", Icons.Default.HistoryEdu, Color(0xFFF57C00), Color(0xFFFF9800), "content/stotra_sankat"),
                    FeatureGridItem("Atharvashirsha", Icons.Default.LibraryBooks, Color(0xFFF57C00), Color(0xFFFF9800), "content/atharvashirsha_ganesh"),
                    FeatureGridItem("108 Names", Icons.Default.ListAlt, Color(0xFFF57C00), Color(0xFFFF9800), "content/names_108"),
                    FeatureGridItem("Festivals", Icons.Default.Celebration, Color(0xFFF57C00), Color(0xFFFF9800), "festival")
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    val chunks = gridItems.chunked(2)
                    chunks.forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            rowItems.forEach { item ->
                                var isPressed by remember { mutableStateOf(false) }
                                val scale by animateFloatAsState(if (isPressed) 0.96f else 1.0f)

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(8.dp)
                                        .height(130.dp)
                                        .scale(scale)
                                        .clickable { onNavigateToRoute(item.route) }
                                        .testTag("feature_grid_${item.title.replace(" ", "_")}"),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.12f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(item.startColor, item.endColor)
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.title,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = item.title,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (rowItems.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 8. Custom Decorative Card instead of standard AdMob block
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) Color(0xFF1E1A18) else Color(0xFFFFF9F3)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ADVERTISEMENT",
                            fontSize = 9.sp,
                            color = Color(0xFFF57C00),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDarkTheme) Color(0xFF161413) else Color(0xFFFFF0E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Adaptive AdMob Banner • Google Policy Compliant",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}


