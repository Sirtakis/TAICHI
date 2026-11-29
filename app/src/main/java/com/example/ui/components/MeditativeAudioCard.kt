package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AmbientAudioState
import com.example.data.model.LocalAppLanguage
import com.example.data.model.MeditativeSoundscape
import com.example.data.model.tr
import kotlin.math.roundToInt

@Composable
fun MeditativeAudioCard(
    state: AmbientAudioState,
    onTogglePlayback: () -> Unit,
    onSelectTrack: (MeditativeSoundscape) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    var lastNonZeroVolume by remember { mutableFloatStateOf(0.55f) }
    if (state.volume > 0.02f) {
        lastNonZeroVolume = state.volume
    }
    val volumePercent = (state.volume * 100f).roundToInt().coerceIn(0, 100)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("meditative_audio_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (state.isPlaying) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (state.isPlaying) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (state.isPlaying) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) {
                            Icons.Filled.GraphicEq
                        } else {
                            Icons.Outlined.MusicNote
                        },
                        contentDescription = null,
                        tint = if (state.isPlaying) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Meditative Hintergrundmusik", "Διαλογιστική μουσική υπόκρουση", "Meditative Background Music"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${state.selectedTrack.localizedTitle(lang)} · ${
                            if (state.isPlaying) {
                                tr("Spielt sanft", "Παίζει απαλά", "Playing softly")
                            } else {
                                state.selectedTrack.localizedSubtitle(lang)
                            }
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.isPlaying) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onTogglePlayback,
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("audio_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (state.isPlaying) {
                            tr("Hintergrundmusik pausieren", "Παύση μουσικής", "Pause background music")
                        } else {
                            tr("Hintergrundmusik abspielen", "Αναπαραγωγή μουσικής", "Play background music")
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.isPlaying) tr("Pause", "Παύση", "Pause") else tr("Abspielen", "Αναπαραγωγή", "Play"))
                }
            }

            // Track selection chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(MeditativeSoundscape.entries, key = { it.id }) { track ->
                    val isSelected = track == state.selectedTrack
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectTrack(track) },
                        label = { Text(track.localizedTitle(lang)) },
                        modifier = Modifier.testTag("audio_track_${track.id}")
                    )
                }
            }

            // Volume Slider Row
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (state.volume > 0.02f) {
                                onVolumeChange(0f)
                            } else {
                                onVolumeChange(lastNonZeroVolume.coerceIn(0.25f, 1f))
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("audio_mute_button")
                    ) {
                        Icon(
                            imageVector = if (state.volume <= 0.02f) {
                                Icons.AutoMirrored.Filled.VolumeOff
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = if (state.volume <= 0.02f) {
                                tr("Ton einschalten", "Ενεργοποίηση ήχου", "Unmute audio")
                            } else {
                                tr("Ton stummschalten", "Σίγαση ήχου", "Mute audio")
                            },
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = state.volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("audio_volume_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )

                    Text(
                        text = "$volumePercent %",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompactAudioMiniBar(
    state: AmbientAudioState,
    onTogglePlayback: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("compact_audio_mini_bar"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.selectedTrack.localizedTitle(lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Slider(
                    value = state.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mini_bar_volume_slider")
                )
            }

            IconButton(
                onClick = onTogglePlayback,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mini_bar_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (state.isPlaying) {
                        tr("Musik pausieren", "Παύση μουσικής", "Pause music")
                    } else {
                        tr("Musik abspielen", "Αναπαραγωγή μουσικής", "Play music")
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
