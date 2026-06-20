package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay

// Beautiful gradient presets for user fallback avatars and atmospheric cards
val AvatarGradients = listOf(
    Brush.linearGradient(colors = listOf(Color(0xFF1877F2), Color(0xFF00C6FF))),
    Brush.linearGradient(colors = listOf(Color(0xFFF12711), Color(0xFFF5AF19))),
    Brush.linearGradient(colors = listOf(Color(0xFF8A2387), Color(0xFFE94057), Color(0xFFF27121))),
    Brush.linearGradient(colors = listOf(Color(0xFF56AB2F), Color(0xFFA8E063))),
    Brush.linearGradient(colors = listOf(Color(0xFF3A7BD5), Color(0xFF3A6073))),
    Brush.linearGradient(colors = listOf(Color(0xFF11998E), Color(0xFF38EF7D)))
)

@Composable
fun LetterAvatar(
    name: String,
    imageUrl: String?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initial = if (name.isNotEmpty()) name.first().uppercaseChar().toString() else "U"
    val gradientIndex = name.length % AvatarGradients.size
    val gradientBrush = AvatarGradients[gradientIndex]

    Box(
        modifier = modifier
            .size(size)
            .shadow(1.dp, CircleShape)
            .clip(CircleShape)
            .then(if (imageUrl.isNullOrBlank()) Modifier.background(gradientBrush) else Modifier)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "$name's profile picture",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = {
                    // Fail silently to show letter fallback beneath
                }
            )
        }
        
        // Show letter fallback if URL is empty OR if loading failed (beneath/transparent overlay)
        if (imageUrl.isNullOrBlank()) {
            Text(
                text = initial,
                color = Color.White,
                fontSize = (size.value * 0.45).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ImagePlaceholder(
    seedText: String,
    modifier: Modifier = Modifier,
    imageUrl: String? = null
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .shadow(1.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        // Linear colored pattern backdrop
        val gradIndex = seedText.length % AvatarGradients.size
        
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val path = Path().apply {
                moveTo(0f, height * 0.4f)
                cubicTo(
                    width * 0.3f, height * 0.2f,
                    width * 0.7f, height * 0.7f,
                    width, height * 0.5f
                )
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }
            
            // Draw colorful gradient sky
            drawRect(
                brush = AvatarGradients[gradIndex],
                size = size
            )
            
            // Draw overlay waves/mountains
            drawPath(
                path = path,
                color = Color.Black.copy(alpha = 0.15f)
            )
        }

        // Live image if exists
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = seedText,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Elegant placeholder overlay with descriptive text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Landscape,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = seedText,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

// Interactive Custom Video Player Mockup
@Composable
fun VideoPlayerPlaceholder(
    videoTitle: String,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentProgress by remember { mutableStateOf(0.12f) }
    var secondsElapsed by remember { mutableStateOf(10) }

    // Incremental progress effect when playing
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isPlaying) {
                delay(1000)
                if (currentProgress < 1.0f) {
                    currentProgress += 0.015f
                    secondsElapsed += 1
                } else {
                    isPlaying = false
                    currentProgress = 0f
                    secondsElapsed = 0
                }
            }
        }
    }

    Box(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Geometric abstract video frame representation
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // draw decorative media visualizer circles
            drawCircle(
                color = Color(0xFF1877F2).copy(alpha = 0.3f),
                radius = w * 0.25f,
                center = Offset(w * 0.7f, h * 0.4f)
            )
            drawCircle(
                color = Color(0xFFFF5252).copy(alpha = 0.2f),
                radius = w * 0.18f,
                center = Offset(w * 0.25f, h * 0.65f)
            )
        }

        // Overlay Title & Watermark
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                .padding(12.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Watermark
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(Color.Red, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("3.4K", color = Color.White, fontSize = 9.sp)
                    }

                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Mute",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { }
                    )
                }

                // Title
                Text(
                    text = videoTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Video Bar controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier.size(32.dp).testTag("video_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White
                        )
                    }

                    Slider(
                        value = currentProgress,
                        onValueChange = {
                            currentProgress = it
                            secondsElapsed = (it * 120).toInt()
                        },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF1877F2),
                            activeTrackColor = Color(0xFF1877F2),
                            inactiveTrackColor = Color.White.copy(alpha = 0.4f)
                        )
                    )

                    val minutes = secondsElapsed / 60
                    val secs = secondsElapsed % 60
                    Text(
                        text = String.format("%02d:%02d", minutes, secs),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
