package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Episode
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.DarkMidnight
import kotlinx.coroutines.delay

@Composable
fun SHANVideoPlayer(
    episode: Episode,
    dramaTitle: String,
    onBack: () -> Unit,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var selectedQuality by remember { mutableStateOf("720p") }
    var showQualityMenu by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var enableSubtitles by remember { mutableStateOf(true) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var currentProgressMs by remember { mutableStateOf(0L) }
    val totalDurationMs = episode.durationSec * 1000L

    var showWhatsAppShare by remember { mutableStateOf(false) }
    var phoneNumber by remember { mutableStateOf("+94") }

    // Subtitle timeline text array
    val subTimeline = listOf(
        0L to "ශාන් කේ ඩ්‍රාමා ආඩම්බරයෙන් ඉදිරිපත් කරයි...",
        5000L to "කොරියානු නාට්‍ය දැන් සිංහල උපසිරැසි සමඟින්න සිංහල භාෂාවෙන්ම!",
        12000L to "අයියා... පරිස්සමින් යන්න... මට බයයි...",
        18000L to "බයවෙන්න එපා නංගි... මම ඉක්මනටම ආපහු එන්නම්.",
        25000L to "සොල්දාදුවනි! සතුරු බලසේනාව අප දෙසට පැමිණෙමින් තිබෙනවා!",
        32000L to "අපි පසු නොබා සටන් කළ යුතුමයි!",
        40000L to "මම ඔයාට ආදරෙයි... මට ඔයාව නැතිකරගන්න බෑ...",
        48000L to "මා දෙස බලන්න... මා සැමදා ඔබ අසලම ඉන්නවා.",
        60000L to "ඔබ නරඹමින් සිටින්නේ $dramaTitle - කොටස ${episode.episodeNumber}"
    )

    // Compute active subtitle
    val activeSubtitle = remember(currentProgressMs, enableSubtitles) {
        if (!enableSubtitles) ""
        else {
            val matched = subTimeline.lastOrNull { currentProgressMs >= it.first }
            matched?.second ?: ""
        }
    }

    // Tick current time
    LaunchedEffect(isPlaying, isBuffering) {
        while (isPlaying && !isBuffering) {
            delay((200 / playbackSpeed).toLong())
            currentProgressMs += 200
            if (currentProgressMs >= totalDurationMs) {
                currentProgressMs = 0L
            }
            onSaveProgress(currentProgressMs, totalDurationMs)
        }
    }

    // Quality simulation lag
    LaunchedEffect(selectedQuality) {
        isBuffering = true
        delay(1500) // Buffer simulation
        isBuffering = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("streaming_video_player")
    ) {
        // Core Video View Container
        if (!isBuffering) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val videoPath = when (selectedQuality) {
                            "1080p" -> episode.videoUrl1080p
                            "720p" -> episode.videoUrl720p
                            "480p" -> episode.videoUrl480p
                            else -> episode.videoUrl360p
                        }
                        setVideoURI(Uri.parse(videoPath))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                update = { view ->
                    if (isPlaying) {
                        view.start()
                    } else {
                        view.pause()
                    }
                }
            )
        }

        // Top Gradient shadow overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                    )
                )
        )

        // Title and Back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .testTag("player_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "පසුපසට",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = dramaTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "${episode.titleSinhala} (සිංහල උපසිරැසි සමඟ)",
                    color = NeonCyan,
                    fontSize = 12.sp
                )
            }
        }

        // Buffering screen overlay
        if (isBuffering) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = NeonCyan,
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "වීඩියෝව බෆර් වෙමින් පවතී ($selectedQuality)...",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "කරුණාකර රැඳී සිටින්න",
                        color = NeonViolet,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Subtitles Overlay Rendering
        if (activeSubtitle.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = activeSubtitle,
                    color = GoldAmber, // Highly legible yellow with outline representation
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Controller Bottom panel
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f))
                    )
                )
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                
                // Seeker Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val floatProgress = if (totalDurationMs > 0) currentProgressMs.toFloat() / totalDurationMs else 0f
                    Slider(
                        value = floatProgress,
                        onValueChange = { currentProgressMs = (it * totalDurationMs).toLong() },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${formatTime(currentProgressMs)} / ${formatTime(totalDurationMs)}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Control Toggles Group
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Play - Pause block
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.testTag("play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "නවතන්න" else "ධාවනය කරන්න",
                                tint = NeonCyan,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        
                        // Speed select
                        IconButton(
                            onClick = {
                                playbackSpeed = when (playbackSpeed) {
                                    1.0f -> 1.5f
                                    1.5f -> 2.0f
                                    2.0f -> 0.75f
                                    else -> 1.0f
                                }
                            }
                        ) {
                            Text(
                                text = "${playbackSpeed}x",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Subtitle checklist & WhatsApp quick links & Quality switches
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Subtitle toggle
                        IconButton(
                            onClick = { enableSubtitles = !enableSubtitles }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Subtitles,
                                contentDescription = "උපසිරැසි ක්‍රියාත්මක/අක්‍රිය",
                                tint = if (enableSubtitles) NeonCyan else Color.White.copy(alpha = 0.5f)
                            )
                        }

                        // WhatsApp Drawer Open Button
                        IconButton(
                            onClick = { showWhatsAppShare = true },
                            modifier = Modifier.testTag("whatsapp_share_trigger")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "බෙදාගන්න",
                                tint = NeonViolet
                            )
                        }

                        // Video Resolution menu
                        Box {
                            TextButton(
                                onClick = { showQualityMenu = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(selectedQuality, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                }
                            }
                            DropdownMenu(
                                expanded = showQualityMenu,
                                onDismissRequest = { showQualityMenu = false },
                                modifier = Modifier.background(DarkSurface)
                            ) {
                                listOf("1080p", "720p", "480p", "360p", "144p").forEach { quality ->
                                    DropdownMenuItem(
                                        text = { Text(text = quality, color = Color.White) },
                                        onClick = {
                                            selectedQuality = quality
                                            showQualityMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // WhatsApp Share Modal sheet wrapper
        if (showWhatsAppShare) {
            AlertDialog(
                onDismissRequest = { showWhatsAppShare = false },
                title = {
                    Text(
                        text = "WhatsApp හරහා සබැඳිය බෙදා හරින්න",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "WhatsApp සබඳතාවය +94 ආකෘතියෙන් ඇතුළත් කර බාගැනීම් සබැඳි සහ සිංහල උපසිරැසි කෙලින්ම යවන්න.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("WhatsApp අංකය (+94)", color = NeonCyan) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = TextSecondary
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("whatsapp_phone_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                        onClick = {
                            showWhatsAppShare = false
                            val sharingMessage = "🎬 *SHAN K DRAMA Sinhala Subtitle Hub*\n\n" +
                                    "✨ නාට්‍යය: *$dramaTitle*\n" +
                                    "📺 කථාංගය: ${episode.titleSinhala}\n" +
                                    "📥 බාගත කිරීම් සබැඳිය: http://shankdrama-links.com/download/${episode.id}\n\n" +
                                    "සිංහල උපසිරැසි සමඟින් උසස් තත්වයෙන් දැන්ම නරඹන්න!"
                            
                            val cleanedPhone = phoneNumber.replace("+", "").replace(" ", "")
                            val intentUri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanedPhone&text=${Uri.encode(sharingMessage)}")
                            val intent = Intent(Intent.ACTION_VIEW, intentUri).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.testTag("whatsapp_send_button")
                    ) {
                        Text("සබැඳිය යවන්න", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWhatsAppShare = false }) {
                        Text("අවලංගු කරන්න", color = TextSecondary)
                    }
                },
                containerColor = DarkSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSecs = ms / 1000
    val mins = totalSecs / 60
    val secs = totalSecs % 60
    return String.format("%02d:%02d", mins, secs)
}
