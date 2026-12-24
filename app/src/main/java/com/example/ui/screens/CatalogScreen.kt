package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DeckOrigin
import com.example.data.GameUiState
import com.example.data.Song
import com.example.ui.components.EqualizerBars
import com.example.ui.components.RecordSleeveCard
import com.example.ui.theme.CoralNeon
import com.example.ui.theme.MintTurntable
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VinylGold
import com.example.ui.theme.WarmCream
import com.example.ui.theme.decadeAccentColor
import com.example.util.AudioPlaybackState
import com.example.util.AudioStatus

@Composable
fun CatalogScreen(
    state: GameUiState,
    audioState: AudioPlaybackState,
    onOriginChange: (DeckOrigin) -> Unit,
    onDecadeChange: (Int?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleSpoilerMask: () -> Unit,
    onToggleSongPreview: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val decades = listOf(1960, 1970, 1980, 1990, 2000, 2010, 2020)

    val filteredSongs = remember(
        state.allSongs,
        state.catalogOriginFilter,
        state.catalogDecadeFilter,
        state.catalogSearchQuery
    ) {
        val query = state.catalogSearchQuery.trim().lowercase()
        state.allSongs.filter { song ->
            val originOk = when (state.catalogOriginFilter) {
                DeckOrigin.MIXED -> true
                DeckOrigin.HUNGARIAN -> song.isHungarian
                DeckOrigin.INTERNATIONAL -> !song.isHungarian
            }
            val decadeOk = state.catalogDecadeFilter == null || song.decade == state.catalogDecadeFilter
            val searchOk = query.isEmpty() ||
                song.title.lowercase().contains(query) ||
                song.artist.lowercase().contains(query) ||
                song.tags.any { it.lowercase().contains(query) }
            originOk && decadeOk && searchOk
        }.sortedWith(compareBy({ it.year }, { it.artist }))
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Slágerkatalógus",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmCream
                    )
                    Text(
                        text = "${filteredSongs.size} dal • koppints bármelyikre belső előnézethez",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleSpoilerMask,
                    modifier = Modifier.testTag("catalog_spoiler_toggle")
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.isSpoilerMaskedInCatalog) VinylGold.copy(alpha = 0.2f) else MintTurntable.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, if (state.isSpoilerMaskedInCatalog) VinylGold else MintTurntable)
                    ) {
                        Icon(
                            imageVector = if (state.isSpoilerMaskedInCatalog) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (state.isSpoilerMaskedInCatalog) "Évszámok mutatása" else "Évszámok elrejtése",
                            tint = if (state.isSpoilerMaskedInCatalog) VinylGold else MintTurntable,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.catalogSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Keresés előadóra, címre, stílusra...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (state.catalogSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Keresés törlése",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VinylGold,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = WarmCream,
                    unfocusedTextColor = WarmCream
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Origin Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DeckOrigin.entries.forEach { origin ->
                    FilterChip(
                        selected = state.catalogOriginFilter == origin,
                        onClick = { onOriginChange(origin) },
                        label = { Text(origin.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (origin == DeckOrigin.HUNGARIAN) CoralNeon.copy(alpha = 0.22f) else VinylGold.copy(alpha = 0.22f),
                            selectedLabelColor = if (origin == DeckOrigin.HUNGARIAN) CoralNeon else VinylGold
                        )
                    )
                }
            }

            // Decade Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = state.catalogDecadeFilter == null,
                    onClick = { onDecadeChange(null) },
                    label = { Text("Összes") }
                )
                decades.forEach { decade ->
                    val accent = decadeAccentColor(decade)
                    FilterChip(
                        selected = state.catalogDecadeFilter == decade,
                        onClick = {
                            onDecadeChange(if (state.catalogDecadeFilter == decade) null else decade)
                        },
                        label = { Text("${decade}-as") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val catalogError = audioState.errorMessage
            if (audioState.status == AudioStatus.ERROR && catalogError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralNeon.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CoralNeon.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = catalogError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralNeon,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (filteredSongs.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Text(
                        text = "Nincs találat erre a szűrőre.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredSongs, key = { it.id }) { song ->
                        val isActive = audioState.activeSongId == song.id
                        val isPlaying = isActive && audioState.status == AudioStatus.PLAYING
                        val isLoading = isActive && audioState.status == AudioStatus.LOADING
                        val accent = decadeAccentColor(song.decade)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSongPreview(song) }
                        ) {
                            RecordSleeveCard(
                                song = song,
                                isYearHidden = state.isSpoilerMaskedInCatalog,
                                highlightColor = if (isPlaying || isLoading) accent else null,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isPlaying || isLoading) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (isPlaying || isLoading) accent else OutlineSubtle),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        isLoading -> CircularProgressIndicator(
                                            color = accent,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        isPlaying -> EqualizerBars(isActive = true, barColor = accent)
                                        else -> Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "${song.title} előnézet lejátszása",
                                            tint = WarmCream,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(14.dp)) }
                }
            }
        }
    }
}
