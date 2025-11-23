package com.example.embeddedmusicplayer

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import java.util.Locale

// --- Color & Style ---
private object Theme {
    val Background = Color(0xff2e3240)
    val Accent = Color(0xff004a77)
    val TextPrimary = Color.White
    val TextSecondary = Color.White.copy(alpha = 0.5f)
    val TrackLightGrey = Color(0xff96989f) // Bar
    val TrackDarkGrey = Color(0xff585b66) // Bar 2
}

// --- Data Model ---
data class Track(
    val title: String,
    val artist: String,
    val coverUrl: String,
    val durationSeconds: Int,
)

@Preview
@Composable
fun PreviewEmbeddedMusicPlayer() {
    val sampleTracks = listOf(
        Track(
            title = "Black Friday (pretty like the sun)",
            artist = "Lost Frequencies, Tom Odell, Poppy Baskcomb",
            coverUrl = "https://i.scdn.co/image/ab67616d0000b273a0fab1c9bdfc54357ddb89a6",
            durationSeconds = 311,
        ),
        Track(
            title = "Calm Down",
            artist = "Rema, Selena Gomez",
            coverUrl = "https://loading/url/png",
            durationSeconds = 200,
        ),
        Track(
            title = "Counting Stars",
            artist = "OneRepublic",
            coverUrl = "https://error/url/png",
            durationSeconds = 244,
        ),
    )

    EmbeddedMusicPlayer(sampleTracks)
}

@OptIn(ExperimentalGlideComposeApi::class, ExperimentalAnimationApi::class)
@Composable
fun EmbeddedMusicPlayer(tracks: List<Track>) {
    val context = LocalContext.current
    val likedTracks = remember { mutableStateMapOf<Int, Boolean>() }
    var currentTrackIndex by remember { mutableIntStateOf(0) }
    val currentTrack = tracks[currentTrackIndex]
    var isPlaying by remember { mutableStateOf(true) }
    var position by remember { mutableFloatStateOf(0f) }

    val onTrackChange = { newIndex: Int ->
        currentTrackIndex = newIndex
        position = 0f // Assuming playback starts from the beginning
        isPlaying = true // Assuming playback starts on track change
    }

    Log.d("EmbeddedPlayer", "LOG--> $currentTrack, $currentTrackIndex, $isPlaying, $position")

    Card(
        modifier = Modifier
            .width(480.dp)
            .wrapContentHeight(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Theme.Background)
    ) {
        Column(modifier = Modifier.padding(32.dp)) {
            // --- Row 1: Track Info ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val placeholderLoading: @Composable () -> Unit = {
                    Box(
                        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Theme.Accent)
                    }
                }
                val placeholderError: @Composable () -> Unit = {
                    Box(
                        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(36.dp),
                            imageVector = Icons.Rounded.ErrorOutline,
                            tint = Theme.TextPrimary,
                            contentDescription = "Album Art Failed",
                        )
                    }
                }
                val placeholderFailure = if (currentTrack.coverUrl.contains("loading")) {
                    placeholderLoading
                } else {
                    placeholderError
                }

                // Album Art
                Crossfade(currentTrack.coverUrl) { url ->
                    GlideImage(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Theme.TrackLightGrey),
                        model = url,
                        loading = placeholder(placeholderLoading),
                        failure = placeholder(placeholderFailure),
                        contentDescription = "Album Art for ${currentTrack.title}",
                        contentScale = ContentScale.Fit,
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Text Info
                AnimatedContent(targetState = currentTrack, label = "TrackInfoAnim") { track ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                            text = track.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Theme.TextPrimary,
                                fontWeight = FontWeight.W500
                            ),
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyLarge.copy(color = Theme.TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Row 2: Timeline ---
            Column {
                Slider(
                    value = position,
                    onValueChange = { position = it },
                    valueRange = 0f..currentTrack.durationSeconds.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Theme.TextPrimary,
                        activeTrackColor = Theme.TextPrimary,
                        inactiveTrackColor = Theme.TrackDarkGrey,
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Helper to format seconds to M:SS or MM:SS
                    val formatTime = { secs: Int ->
                        val minutes = secs / 60
                        val seconds = secs % 60
                        String.format(Locale.US, "%d:%02d", minutes, seconds)
                    }

                    Text(
                        text = formatTime(position.toInt()),
                        style = MaterialTheme.typography.labelMedium,
                        color = Theme.TextSecondary
                    )
                    Text(
                        text = formatTime(currentTrack.durationSeconds),
                        style = MaterialTheme.typography.labelMedium,
                        color = Theme.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // --- Row 3: Controls ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Repeat
                    IconButton(onClick = { position = 0f }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = Theme.TextPrimary,
                        )
                    }

                    // Previous
                    IconButton(
                        onClick = {
                            val newIndex =
                                if (currentTrackIndex == 0) tracks.size - 1 else currentTrackIndex - 1
                            onTrackChange(newIndex)
                        }, modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(36.dp),
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Track",
                            tint = Theme.TextPrimary,
                        )
                    }

                    // Play/Pause (The Hero Button)
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Theme.Accent)
                            .clickable {
                                isPlaying = !isPlaying
                            }, contentAlignment = Alignment.Center
                    ) {
                        // Smooth icon transition
                        AnimatedContent(
                            targetState = isPlaying, label = "PlayPauseAnim"
                        ) { playing ->
                            Icon(
                                modifier = Modifier.size(48.dp),
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = Theme.TextPrimary,
                            )
                        }
                    }

                    // Next
                    IconButton(
                        onClick = {
                            val newIndex =
                                if (currentTrackIndex == tracks.size - 1) 0 else currentTrackIndex + 1
                            onTrackChange(newIndex)
                        }, modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(36.dp),
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next Track",
                            tint = Theme.TextPrimary,
                        )
                    }

                    // Like/Unlike
                    LikeButton(
                        isLiked = likedTracks.getOrDefault(currentTrackIndex, false), onClick = {
                            val newLikedState = !likedTracks.getOrDefault(currentTrackIndex, false)
                            likedTracks[currentTrackIndex] = newLikedState
                            val message = if (newLikedState) "Liked" else "Unliked"
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        })
                }
            }
        }
    }
}

@Composable
fun LikeButton(isLiked: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (isLiked) 1.2f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "LikeScale",
    )
    val color by animateColorAsState(
        targetValue = if (isLiked) Color.Red else Theme.TextPrimary,
        label = "LikeColor",
    )

    IconButton(onClick = onClick, modifier = Modifier.size(36.dp)) {
        Icon(
            modifier = Modifier.scale(scale),
            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isLiked) "Unlike" else "Like",
            tint = color,
        )
    }
}
