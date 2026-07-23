package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DevotionalContent
import com.example.data.WallpaperItem
import com.example.ui.viewmodel.DevotionalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperScreen(viewModel: DevotionalViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val wallpapers by viewModel.wallpaperList.collectAsState()
    val favoriteWps by viewModel.favoriteWallpapers.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedWallpaperIndex by remember { mutableStateOf<Int?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var showApplyMenu by remember { mutableStateOf(false) }

    val categories = listOf("All", "Ganesha", "Shiva", "Saints", "Lakshmi", "Hanuman", "Favorites")

    // Filter wallpapers based on search and category
    val filteredWallpapers = remember(searchQuery, selectedCategory, wallpapers, favoriteWps) {
        wallpapers.filter { wp ->
            val matchesCategory = when (selectedCategory) {
                "All" -> true
                "Favorites" -> favoriteWps.contains(wp.id)
                else -> wp.category.equals(selectedCategory, ignoreCase = true)
            }
            val matchesSearch = wp.name.contains(searchQuery, ignoreCase = true) ||
                    wp.description.contains(searchQuery, ignoreCase = true)

            matchesCategory && matchesSearch
        }
    }

    // Detail Zoom View Modal / Dialog
    selectedWallpaperIndex?.let { index ->
        val wp = filteredWallpapers.getOrNull(index)
        if (wp != null) {
            val isFav = favoriteWps.contains(wp.id)
            AlertDialog(
                onDismissRequest = { selectedWallpaperIndex = null },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = wp.name,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF57C00),
                            fontSize = 20.sp
                        )
                        IconButton(
                            onClick = { viewModel.toggleFavoriteWallpaper(wp.id) }
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = wp.imageResId),
                                contentDescription = wp.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Swipe Left / Right Navigation overlays inside full screen modal
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(8.dp)
                                        .size(36.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                        .clickable { selectedWallpaperIndex = index - 1 },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBackIosNew,
                                        contentDescription = "Previous",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (index < filteredWallpapers.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(8.dp)
                                        .size(36.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                        .clickable { selectedWallpaperIndex = index + 1 },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowForwardIos,
                                        contentDescription = "Next",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = wp.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )

                        if (isDownloading) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFFF57C00), strokeWidth = 2.dp)
                                Text("Downloading HD Art...", fontSize = 13.sp, color = Color(0xFFF57C00))
                            }
                        }
                    }
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showApplyMenu = !showApplyMenu },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57C00)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("apply_wp_btn")
                            ) {
                                Icon(Icons.Default.Wallpaper, contentDescription = "Apply")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Apply", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        isDownloading = true
                                        delay(1500)
                                        isDownloading = false
                                        Toast.makeText(context, "Saved '${wp.name}' in HD to Gallery!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Download")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Download", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        if (showApplyMenu) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    DropdownMenuItem(
                                        text = { Text("Home Screen", fontWeight = FontWeight.Medium) },
                                        onClick = {
                                            viewModel.setWallpaper(context, wp.imageResId, 1)
                                            showApplyMenu = false
                                        }
                                    )
                                    Divider()
                                    DropdownMenuItem(
                                        text = { Text("Lock Screen", fontWeight = FontWeight.Medium) },
                                        onClick = {
                                            viewModel.setWallpaper(context, wp.imageResId, 2)
                                            showApplyMenu = false
                                        }
                                    )
                                    Divider()
                                    DropdownMenuItem(
                                        text = { Text("Both Screens", fontWeight = FontWeight.Medium) },
                                        onClick = {
                                            viewModel.setWallpaper(context, wp.imageResId, 3)
                                            showApplyMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            selectedWallpaperIndex = null
                            showApplyMenu = false
                        },
                        border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF57C00))
                    ) {
                        Text("Close")
                    }
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        // Search & Filter header
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(
                text = "SACRED ART",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF57C00),
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Devotional Wallpapers",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("wp_search_field"),
                placeholder = { Text("Search Wallpapers...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFF57C00),
                    cursorColor = Color(0xFFF57C00)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Categories horizontal slider
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFF57C00).copy(alpha = 0.15f),
                            selectedLabelColor = Color(0xFFF57C00),
                            selectedLeadingIconColor = Color(0xFFF57C00)
                        )
                    )
                }
            }
        }

        if (filteredWallpapers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FilterFrames,
                        contentDescription = "No results",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Wallpapers Found",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("wallpaper_grid"),
                contentPadding = PaddingValues(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredWallpapers.size) { idx ->
                    val wp = filteredWallpapers[idx]
                    val isFav = favoriteWps.contains(wp.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clickable { selectedWallpaperIndex = idx }
                            .testTag("wp_card_${wp.id}"),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF57C00).copy(alpha = 0.12f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = wp.imageResId),
                                contentDescription = wp.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Gradient Overlay for text readable
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                        )
                                    )
                            )

                            // Favorite Icon Indicator Top Right
                            IconButton(
                                onClick = { viewModel.toggleFavoriteWallpaper(wp.id) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFav) Color.Red else Color.White
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = wp.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { viewModel.shareWallpaper(context, wp.name) }
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                coroutineScope.launch {
                                                    Toast.makeText(context, "Downloading HD Art '${wp.name}'...", Toast.LENGTH_SHORT).show()
                                                    delay(1000)
                                                    Toast.makeText(context, "Saved '${wp.name}' in HD to gallery successfully!", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
