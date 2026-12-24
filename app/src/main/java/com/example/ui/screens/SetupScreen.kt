package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DeckOrigin
import com.example.data.GameUiState
import com.example.ui.theme.CoralNeon
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MintTurntable
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PlayerPalette
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VinylGold
import com.example.ui.theme.WarmCream
import com.example.ui.theme.decadeAccentColor

@Composable
fun SetupScreen(
    state: GameUiState,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onRenamePlayer: (Int, String) -> Unit,
    onSelectOrigin: (DeckOrigin) -> Unit,
    onToggleDecade: (Int) -> Unit,
    onClearDecades: () -> Unit,
    onSelectTargetCards: (Int) -> Unit,
    onToggleIntroDuel: () -> Unit,
    onToggleInstrumental: () -> Unit,
    onToggleYearTrap: () -> Unit,
    onToggleStealPhase: () -> Unit,
    onOpenRules: () -> Unit,
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val decades = listOf(1960, 1970, 1980, 1990, 2000, 2010, 2020)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_vinyl)
    } else null

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 5f)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_vinyl,
                            contentDescription = "Dj Tamás buliban bakelitlemezzel",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to ObsidianCanvas.copy(alpha = 0.04f),
                                        0.62f to ObsidianCanvas.copy(alpha = 0.08f),
                                        0.82f to ObsidianCanvas.copy(alpha = 0.62f),
                                        1.0f to ObsidianCanvas.copy(alpha = 0.90f)
                                    )
                                )
                        )
                        // Rules quick button top-right
                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .testTag("rules_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ObsidianCanvas.copy(alpha = 0.68f),
                                border = BorderStroke(1.dp, OutlineSubtle)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = "Játékszabályok",
                                    tint = WarmCream,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = "Csak egy dal kell, s egy jó barát...",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmCream,
                            maxLines = 2,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        )
                    }
                }
            }

            // Players Section
            item {
                SectionCard(
                    title = "Játékosok (${state.players.size}/6)",
                    trailingAction = {
                        if (state.players.size < 6) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MintTurntable.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MintTurntable.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onAddPlayer)
                                    .testTag("add_player_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Játékos hozzáadása",
                                        tint = MintTurntable,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Hozzáad",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MintTurntable
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.players.forEachIndexed { idx, player ->
                            val color = PlayerPalette[idx % PlayerPalette.size]
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(color.copy(alpha = 0.22f))
                                ) {
                                    Text(
                                        text = player.name.take(1).uppercase().ifEmpty { "${idx + 1}" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = color
                                    )
                                }
                                OutlinedTextField(
                                    value = player.name,
                                    onValueChange = { onRenamePlayer(player.id, it) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = color,
                                        unfocusedBorderColor = OutlineSubtle,
                                        focusedTextColor = WarmCream,
                                        unfocusedTextColor = WarmCream
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("player_name_input_$idx")
                                )
                                if (state.players.size > 2) {
                                    IconButton(
                                        onClick = { onRemovePlayer(player.id) },
                                        modifier = Modifier.testTag("remove_player_$idx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "${player.name} eltávolítása",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Deck Origin & Decade Filters
            item {
                SectionCard(
                    title = "Zenei pakli és évtized-szűrő",
                    subtitle = "${state.matchingDeckCount} egyező sláger a pakliban"
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DeckOrigin.entries.forEach { origin ->
                            val selected = state.config.origin == origin
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) VinylGold else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, if (selected) VinylGold else OutlineSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectOrigin(origin) }
                                    .testTag("origin_${origin.name.lowercase()}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (origin == DeckOrigin.INTERNATIONAL) Icons.Rounded.Public else Icons.Rounded.LibraryMusic,
                                        contentDescription = null,
                                        tint = if (selected) ObsidianCanvas else VinylGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = origin.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ObsidianCanvas else WarmCream
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = state.config.selectedDecades.isEmpty(),
                            onClick = onClearDecades,
                            label = { Text("Minden korszak") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VinylGold.copy(alpha = 0.22f),
                                selectedLabelColor = VinylGold
                            ),
                            modifier = Modifier.testTag("decade_all")
                        )
                        decades.forEach { decade ->
                            val selected = state.config.selectedDecades.contains(decade)
                            val accent = decadeAccentColor(decade)
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleDecade(decade) },
                                label = { Text("${decade}-as") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                ),
                                modifier = Modifier.testTag("decade_$decade")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Győzelmi cél (kártya)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 7, 10).forEach { count ->
                                val selected = state.config.targetCardsToWin == count
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MintTurntable else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectTargetCards(count) }
                                        .testTag("target_$count")
                                ) {
                                    Text(
                                        text = "$count db",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ObsidianCanvas else WarmCream,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Special Rounds & Rules
            item {
                SectionCard(title = "Fűszerek és különleges körök") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SpecialToggleRow(
                            icon = Icons.Rounded.Timer,
                            tint = CoralNeon,
                            title = "Intro-párbaj (3 mp)",
                            subtitle = "Néhány körben csak az első 3 másodperc szól.",
                            checked = state.config.enableIntroDuel,
                            onCheckedChange = { onToggleIntroDuel() },
                            testTag = "toggle_intro_duel"
                        )
                        SpecialToggleRow(
                            icon = Icons.Rounded.GraphicEq,
                            tint = ElectricViolet,
                            title = "Hangszeres / Karaoke körök",
                            subtitle = "Ének nélkül vagy hangszeres leírással indul a tipp.",
                            checked = state.config.enableInstrumentalRounds,
                            onCheckedChange = { onToggleInstrumental() },
                            testTag = "toggle_instrumental"
                        )
                        SpecialToggleRow(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = MintTurntable,
                            title = "Évszám-csapda (±1 év)",
                            subtitle = "Egy évnyi tévedés is +1 részpontot menthet.",
                            checked = state.config.enableYearTrap,
                            onCheckedChange = { onToggleYearTrap() },
                            testTag = "toggle_year_trap"
                        )
                        SpecialToggleRow(
                            icon = Icons.Rounded.Bolt,
                            tint = VinylGold,
                            title = "Lopás / Blokkolás fázis",
                            subtitle = "Másik játékos ráteheti a zsetonját egy rossz helyre.",
                            checked = state.config.enableStealPhase,
                            onCheckedChange = { onToggleStealPhase() },
                            testTag = "toggle_steal"
                        )
                    }
                }
            }

            // Status Error Warning
            item {
                AnimatedVisibility(visible = state.matchingDeckCount < state.players.size + 3) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = CoralNeon.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, CoralNeon.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Legalább ${state.players.size + 3} dal kell a játékhoz! Kapcsolj be még évtizedet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralNeon,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Primary Start CTA
            item {
                Button(
                    onClick = onStartGame,
                    enabled = state.matchingDeckCount >= state.players.size + 3,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VinylGold,
                        contentColor = ObsidianCanvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("start_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Játék indítása",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String? = null,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmCream
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SpecialToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = WarmCream
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianCanvas,
                checkedTrackColor = tint
            )
        )
    }
}
