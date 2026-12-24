package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameUiState
import com.example.data.Player
import com.example.ui.components.ConfettiBurstCanvas
import com.example.ui.components.RecordSleeveCard
import com.example.ui.theme.MintTurntable
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PlayerPalette
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VinylGold
import com.example.ui.theme.WarmCream

@Composable
fun ResultsScreen(
    state: GameUiState,
    onRematch: () -> Unit,
    onBackToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ranked = state.players.sortedWith(
        compareByDescending<Player> { it.score }
            .thenByDescending { it.timeline.size }
            .thenByDescending { it.exactHits }
    )
    val winner = ranked.firstOrNull()
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_party_empty)
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        ConfettiBurstCanvas(modifier = Modifier.fillMaxSize())

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
            ) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, VinylGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(22.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_party_empty,
                                contentDescription = "Győzelmi trófea illusztráció",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .aspectRatio(4f / 3f)
                                    .clip(MaterialTheme.shapes.large)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "AZ IDŐVONAL BAJNOKA",
                                style = MaterialTheme.typography.labelMedium,
                                color = VinylGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = winner?.name ?: "Gratulálunk!",
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.displayMedium,
                                color = WarmCream,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${winner?.score ?: 0} pont • ${winner?.timeline?.size ?: 0} kártya • ${state.roundNumber} kör",
                                style = MaterialTheme.typography.titleMedium,
                                color = MintTurntable
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Végeredmény",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmCream
                    )
                }

                itemsIndexed(ranked, key = { _, p -> p.id }) { idx, player ->
                    val color = PlayerPalette[player.colorIndex % PlayerPalette.size]
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, if (idx == 0) VinylGold else OutlineSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == 0) VinylGold else color.copy(alpha = 0.2f))
                            ) {
                                if (idx == 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Első hely",
                                        tint = ObsidianCanvas,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${idx + 1}.",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = color
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = player.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmCream
                                )
                                Text(
                                    text = "${player.timeline.size} kártya • ${player.exactHits} telitalálat • ${player.stealsWon} lopás",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${player.score} pt",
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (idx == 0) VinylGold else color
                            )
                        }
                    }
                }

                if (winner != null && winner.timeline.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${winner.name} győztes idővonala",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCream
                        )
                    }
                    itemsIndexed(winner.timeline.sortedBy { it.year }, key = { _, s -> "win_${s.id}" }) { _, song ->
                        RecordSleeveCard(song = song)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onBackToSetup,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("back_to_setup_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Tune, contentDescription = null, tint = WarmCream)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Beállítások", color = WarmCream)
                        }
                        Button(
                            onClick = onRematch,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VinylGold,
                                contentColor = ObsidianCanvas
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("rematch_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Visszavágó", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}
