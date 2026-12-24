package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GamePhase
import com.example.data.GameUiState
import com.example.data.PlacementOutcome
import com.example.data.Player
import com.example.data.RoundSpecialType
import com.example.data.Song
import com.example.ui.components.EqualizerBars
import com.example.ui.components.MiniTokenCounterRow
import com.example.ui.components.RecordSleeveCard
import com.example.ui.components.RoundTypePill
import com.example.ui.components.SpinningVinylDisc
import com.example.ui.components.TimelineDropSlot
import com.example.ui.components.TokenPillButton
import com.example.ui.theme.CoralNeon
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintTurntable
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PlayerPalette
import com.example.ui.theme.SkyWave
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VinylGold
import com.example.ui.theme.WarmCream
import com.example.ui.theme.decadeAccentColor
import com.example.util.AudioPlaybackState
import com.example.util.AudioStatus
import com.example.util.MusicLauncher
import com.example.util.MusicService

@Composable
fun GameplayScreen(
    state: GameUiState,
    audioState: AudioPlaybackState,
    onRevealFromCurtain: () -> Unit,
    onSelectSlot: (Int) -> Unit,
    onToggleAllIn: () -> Unit,
    onUseSwap: () -> Unit,
    onSetTimerPreset: (Int) -> Unit,
    onToggleAudio: () -> Unit,
    onReplayAudio: () -> Unit,
    onLockIn: () -> Unit,
    onBeginSteal: (Int) -> Unit,
    onCancelSteal: () -> Unit,
    onSubmitSteal: (Int, Int) -> Unit,
    onSkipSteal: () -> Unit,
    onToggleArtistBonus: () -> Unit,
    onNextTurn: () -> Unit,
    onToggleMute: () -> Unit,
    onRequestQuit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Persistent Match Top Bar
        MatchTopBar(
            roundNumber = state.roundNumber,
            deckRemaining = state.deck.size,
            targetCards = state.config.targetCardsToWin,
            isMuted = state.isSoundMuted,
            onToggleMute = onToggleMute,
            onQuitClick = onRequestQuit
        )

        // Compact Player Score Strip
        PlayerScoreStrip(
            players = state.players,
            activePlayerId = state.activePlayer?.id,
            targetCards = state.config.targetCardsToWin
        )

        AnimatedContent(
            targetState = state.phase,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "phase_transition",
            modifier = Modifier.weight(1f)
        ) { phase ->
            when (phase) {
                GamePhase.PASS_CURTAIN -> PassCurtainView(
                    player = state.activePlayer,
                    roundType = state.currentRoundType,
                    roundNumber = state.roundNumber,
                    onReady = onRevealFromCurtain
                )
                GamePhase.PLAYING -> ActiveTurnView(
                    state = state,
                    audioState = audioState,
                    onSelectSlot = onSelectSlot,
                    onToggleAllIn = onToggleAllIn,
                    onUseSwap = onUseSwap,
                    onSetTimerPreset = onSetTimerPreset,
                    onToggleAudio = onToggleAudio,
                    onReplayAudio = onReplayAudio,
                    onLockIn = onLockIn
                )
                GamePhase.STEAL_OPPORTUNITY -> StealOpportunityView(
                    state = state,
                    onBeginSteal = onBeginSteal,
                    onCancelSteal = onCancelSteal,
                    onSubmitSteal = onSubmitSteal,
                    onSkipSteal = onSkipSteal
                )
                GamePhase.REVEAL -> RevealView(
                    state = state,
                    audioState = audioState,
                    onToggleAudio = onToggleAudio,
                    onToggleArtistBonus = onToggleArtistBonus,
                    onNextTurn = onNextTurn
                )
                else -> Spacer(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun MatchTopBar(
    roundNumber: Int,
    deckRemaining: Int,
    targetCards: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onQuitClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        IconButton(onClick = onQuitClick, modifier = Modifier.testTag("quit_game_button")) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kilépés a meccsből",
                tint = WarmCream
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Text(
                    text = "$roundNumber. kör • Cél: $targetCards kártya • Pakli: $deckRemaining",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmCream,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mute_toggle_button")) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isMuted) "Hang bekapcsolása" else "Némítás",
                tint = if (isMuted) CoralNeon else MintTurntable
            )
        }
    }
}

@Composable
private fun PlayerScoreStrip(
    players: List<Player>,
    activePlayerId: Int?,
    targetCards: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        players.forEach { player ->
            val isActive = player.id == activePlayerId
            val color = PlayerPalette[player.colorIndex % PlayerPalette.size]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isActive) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) color else OutlineSubtle
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmCream
                        )
                        Text(
                            text = "${player.score} pt",
                            style = MaterialTheme.typography.labelMedium,
                            color = color
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${player.timeline.size}/$targetCards",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MiniTokenCounterRow(
                            swaps = player.swapTokens,
                            doubles = player.doubleTokens,
                            steals = player.stealTokens
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassCurtainView(
    player: Player?,
    roundType: RoundSpecialType,
    roundNumber: Int,
    onReady: () -> Unit
) {
    val color = player?.let { PlayerPalette[it.colorIndex % PlayerPalette.size] } ?: VinylGold
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.5.dp, color.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(28.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.18f),
                    border = BorderStroke(2.dp, color)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "Szpojler védelem aktív",
                        tint = color,
                        modifier = Modifier
                            .padding(18.dp)
                            .size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "ADD ÁT A TELEFONT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = player?.name ?: "Következő játékos",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.displayMedium,
                    color = color,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                RoundTypePill(roundType = roundType)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = roundType.shortDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onReady,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = color,
                        contentColor = ObsidianCanvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("ready_turn_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Visibility, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Készen állok • $roundNumber. kör",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTurnView(
    state: GameUiState,
    audioState: AudioPlaybackState,
    onSelectSlot: (Int) -> Unit,
    onToggleAllIn: () -> Unit,
    onUseSwap: () -> Unit,
    onSetTimerPreset: (Int) -> Unit,
    onToggleAudio: () -> Unit,
    onReplayAudio: () -> Unit,
    onLockIn: () -> Unit
) {
    val active = state.activePlayer ?: return
    val song = state.currentSong ?: return
    val playerColor = PlayerPalette[active.colorIndex % PlayerPalette.size]
    val sortedTimeline = active.timeline.sortedBy { it.year }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(0.46f)) {
                    MysteryVinylDeckCard(
                        state = state,
                        audioState = audioState,
                        song = song,
                        accentColor = playerColor,
                        onSetTimerPreset = onSetTimerPreset,
                        onToggleAudio = onToggleAudio,
                        onReplayAudio = onReplayAudio,
                        onToggleAllIn = onToggleAllIn,
                        onUseSwap = onUseSwap
                    )
                }
                Column(modifier = Modifier.weight(0.54f)) {
                    TimelinePickerSection(
                        timeline = sortedTimeline,
                        selectedSlot = state.selectedSlotIndex,
                        accentColor = playerColor,
                        onSelectSlot = onSelectSlot,
                        isAllIn = state.isAllInActive,
                        onLockIn = onLockIn,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        MysteryVinylDeckCard(
                            state = state,
                            audioState = audioState,
                            song = song,
                            accentColor = playerColor,
                            onSetTimerPreset = onSetTimerPreset,
                            onToggleAudio = onToggleAudio,
                            onReplayAudio = onReplayAudio,
                            onToggleAllIn = onToggleAllIn,
                            onUseSwap = onUseSwap
                        )
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Text(
                                text = "${active.name} idővonala",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmCream
                            )
                            Text(
                                text = "Válassz helyet a kártyának",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Drop slot before first card
                    item {
                        TimelineDropSlot(
                            slotIndex = 0,
                            label = if (sortedTimeline.isEmpty()) "Első kártya" else "${sortedTimeline.first().year} előtt",
                            isSelected = state.selectedSlotIndex == 0,
                            accentColor = if (state.isAllInActive) CoralNeon else playerColor,
                            onClick = { onSelectSlot(0) }
                        )
                    }

                    sortedTimeline.forEachIndexed { idx, placedSong ->
                        item(key = placedSong.id) {
                            RecordSleeveCard(song = placedSong)
                        }
                        item(key = "slot_${idx + 1}") {
                            val nextSong = sortedTimeline.getOrNull(idx + 1)
                            val label = if (nextSong == null) {
                                "${placedSong.year} után"
                            } else if (placedSong.year == nextSong.year) {
                                "${placedSong.year} mellé"
                            } else {
                                "${placedSong.year} – ${nextSong.year} közé"
                            }
                            TimelineDropSlot(
                                slotIndex = idx + 1,
                                label = label,
                                isSelected = state.selectedSlotIndex == idx + 1,
                                accentColor = if (state.isAllInActive) CoralNeon else playerColor,
                                onClick = { onSelectSlot(idx + 1) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }

                // Bottom Sticky Lock-in CTA
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onLockIn,
                        enabled = state.selectedSlotIndex != null,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isAllInActive) CoralNeon else VinylGold,
                            contentColor = ObsidianCanvas
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(54.dp)
                            .testTag("lock_in_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Lock, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isAllInActive) {
                                "ALL-IN tipp véglegesítése"
                            } else {
                                "Tipp véglegesítése"
                            },
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MysteryVinylDeckCard(
    state: GameUiState,
    audioState: AudioPlaybackState,
    song: Song,
    accentColor: Color,
    onSetTimerPreset: (Int) -> Unit,
    onToggleAudio: () -> Unit,
    onReplayAudio: () -> Unit,
    onToggleAllIn: () -> Unit,
    onUseSwap: () -> Unit
) {
    val active = state.activePlayer ?: return
    val isInstrumental = state.currentRoundType == RoundSpecialType.INSTRUMENTAL
    val isIntro = state.currentRoundType == RoundSpecialType.INTRO_DUEL
    val isThisSongActive = audioState.activeSongId == song.id
    val isPlaying = isThisSongActive && audioState.status == AudioStatus.PLAYING
    val isLoading = isThisSongActive && audioState.status == AudioStatus.LOADING
    val isError = isThisSongActive && audioState.status == AudioStatus.ERROR
    val clipLimitMs = (state.timerTotalSeconds * 1000L).coerceAtMost(audioState.durationMs.coerceAtLeast(3000L))
    val displayedPositionMs = if (isThisSongActive) audioState.positionMs.coerceAtMost(clipLimitMs) else 0L
    val progress = if (clipLimitMs > 0L) displayedPositionMs.toFloat() / clipLimitMs.toFloat() else 0f
    val statusColor = if (state.isAllInActive) CoralNeon else accentColor

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (state.isAllInActive) 2.dp else 1.dp,
            color = if (state.isAllInActive) CoralNeon else OutlineSubtle
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                RoundTypePill(roundType = state.currentRoundType)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (song.isHungarian) CoralNeon.copy(alpha = 0.16f) else SkyWave.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (song.isHungarian) "MAGYAR SLÁGER" else "NEMZETKÖZI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (song.isHungarian) CoralNeon else SkyWave,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SpinningVinylDisc(
                    isSpinning = isPlaying,
                    centerLabel = if (state.isAllInActive) "2×" else "?",
                    accentColor = statusColor,
                    size = 112.dp
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = when {
                                isLoading -> "Keresés..."
                                isPlaying -> "Szól a lemez"
                                isError -> "Nincs előnézet"
                                isThisSongActive && audioState.status == AudioStatus.ENDED -> "Vége a részletnek"
                                else -> "Rejtett lemez"
                            },
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmCream
                        )
                        EqualizerBars(
                            isActive = isPlaying,
                            barColor = statusColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isError && audioState.errorMessage != null) {
                            audioState.errorMessage
                        } else {
                            "Szpojlervédelem aktív: a dal közvetlenül az appban szól."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isError) CoralNeon else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isInstrumental || isIntro) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElectricViolet.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Tipp: ${song.hint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmCream,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary In-App Audio Controls (Play/Pause + Replay)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onToggleAudio,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = statusColor,
                        contentColor = ObsidianCanvas
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("inapp_play_toggle_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = ObsidianCanvas,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Betöltés...",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Szünet" else "Lejátszás",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isPlaying -> "Szünet"
                                isThisSongActive && audioState.status == AudioStatus.PAUSED -> "Folytatás"
                                isThisSongActive && audioState.status == AudioStatus.ENDED -> "Újra"
                                else -> "Lejátszás"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onReplayAudio)
                        .testTag("inapp_replay_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Elölről",
                            tint = WarmCream,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Elölről",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmCream
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real In-App Progress & Clip Limit Selector (3s Intro / 15s / 30s)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(3, 15, 30).forEach { sec ->
                    val selected = state.timerTotalSeconds == sec
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) statusColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetTimerPreset(sec) }
                            .testTag("timer_preset_$sec")
                    ) {
                        Text(
                            text = "${sec} mp",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) statusColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${formatSeconds(displayedPositionMs)} / ${formatSeconds(clipLimitMs)}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPlaying) statusColor else WarmCream
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = statusColor,
                trackColor = OutlineSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tactics Token Row: Csere & Duplázás (All-in)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TokenPillButton(
                    label = "Csere",
                    count = active.swapTokens,
                    icon = Icons.Rounded.SwapHoriz,
                    color = MintTurntable,
                    onClick = onUseSwap,
                    testTag = "token_swap_button",
                    modifier = Modifier.weight(1f)
                )
                TokenPillButton(
                    label = "Duplázás",
                    count = active.doubleTokens,
                    icon = Icons.Rounded.ElectricBolt,
                    color = CoralNeon,
                    isActive = state.isAllInActive,
                    onClick = onToggleAllIn,
                    testTag = "token_double_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private fun formatSeconds(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val sec = totalSec % 60L
    val min = totalSec / 60L
    return "%d:%02d".format(min, sec)
}

@Composable
private fun TimelinePickerSection(
    timeline: List<Song>,
    selectedSlot: Int?,
    accentColor: Color,
    isAllIn: Boolean,
    onSelectSlot: (Int) -> Unit,
    onLockIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                TimelineDropSlot(
                    slotIndex = 0,
                    label = if (timeline.isEmpty()) "Első kártya" else "${timeline.first().year} előtt",
                    isSelected = selectedSlot == 0,
                    accentColor = if (isAllIn) CoralNeon else accentColor,
                    onClick = { onSelectSlot(0) }
                )
            }
            timeline.forEachIndexed { idx, placedSong ->
                item(key = placedSong.id) { RecordSleeveCard(song = placedSong) }
                item(key = "slot_w_${idx + 1}") {
                    val nextSong = timeline.getOrNull(idx + 1)
                    val label = if (nextSong == null) {
                        "${placedSong.year} után"
                    } else {
                        "${placedSong.year} – ${nextSong.year} közé"
                    }
                    TimelineDropSlot(
                        slotIndex = idx + 1,
                        label = label,
                        isSelected = selectedSlot == idx + 1,
                        accentColor = if (isAllIn) CoralNeon else accentColor,
                        onClick = { onSelectSlot(idx + 1) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onLockIn,
            enabled = selectedSlot != null,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isAllIn) CoralNeon else VinylGold,
                contentColor = ObsidianCanvas
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("lock_in_button")
        ) {
            Icon(imageVector = Icons.Rounded.Lock, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isAllIn) "ALL-IN tipp véglegesítése" else "Tipp véglegesítése",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StealOpportunityView(
    state: GameUiState,
    onBeginSteal: (Int) -> Unit,
    onCancelSteal: () -> Unit,
    onSubmitSteal: (Int, Int) -> Unit,
    onSkipSteal: () -> Unit
) {
    val active = state.activePlayer ?: return
    val sortedTimeline = active.timeline.sortedBy { it.year }
    val eligibleThieves = state.players.filter { it.id != active.id && it.stealTokens > 0 }
    val selectingThief = state.selectingStealForPlayerId?.let { id ->
        state.players.find { it.id == id }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 620.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.5.dp, VinylGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = VinylGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Lopási esély!",
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.headlineMedium,
                                color = VinylGold
                            )
                            Text(
                                text = "${active.name} rögzítette a tippjét. Ha szerintetek rossz helyre tette, valaki ellophatja!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    if (selectingThief == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            eligibleThieves.forEach { thief ->
                                val c = PlayerPalette[thief.colorIndex % PlayerPalette.size]
                                OutlinedButton(
                                    onClick = { onBeginSteal(thief.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, c),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("steal_player_${thief.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = c
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${thief.name} lopni próbál (${thief.stealTokens} zseton)",
                                        color = WarmCream
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onSkipSteal,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VinylGold,
                                contentColor = ObsidianCanvas
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("skip_steal_button")
                        ) {
                            Text(
                                text = "Nincs lopás — Felfedés!",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    } else {
                        Text(
                            text = "${selectingThief.name}: válassz másik helyet az idővonalon!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MintTurntable
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onCancelSteal,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Mégsem", color = WarmCream)
                        }
                    }
                }
            }
        }

        if (selectingThief != null) {
            item {
                val activeLocked = state.selectedSlotIndex == 0
                TimelineDropSlot(
                    slotIndex = 0,
                    label = if (activeLocked) "${active.name} választása (foglalt)" else "${sortedTimeline.firstOrNull()?.year ?: ""} előtt",
                    isSelected = false,
                    accentColor = MintTurntable,
                    onClick = { if (!activeLocked) onSubmitSteal(selectingThief.id, 0) }
                )
            }
            sortedTimeline.forEachIndexed { idx, song ->
                item(key = "steal_card_${song.id}") { RecordSleeveCard(song = song) }
                item(key = "steal_slot_${idx + 1}") {
                    val slotIdx = idx + 1
                    val activeLocked = state.selectedSlotIndex == slotIdx
                    val nextYear = sortedTimeline.getOrNull(idx + 1)?.year
                    val label = when {
                        activeLocked -> "${active.name} választása (foglalt)"
                        nextYear == null -> "${song.year} után"
                        else -> "${song.year} – $nextYear közé"
                    }
                    TimelineDropSlot(
                        slotIndex = slotIdx,
                        label = label,
                        isSelected = false,
                        accentColor = MintTurntable,
                        onClick = { if (!activeLocked) onSubmitSteal(selectingThief.id, slotIdx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RevealView(
    state: GameUiState,
    audioState: AudioPlaybackState,
    onToggleAudio: () -> Unit,
    onToggleArtistBonus: () -> Unit,
    onNextTurn: () -> Unit
) {
    val context = LocalContext.current
    val result = state.revealResult ?: return
    val song = result.song
    val isThisPlaying = audioState.activeSongId == song.id && audioState.status == AudioStatus.PLAYING
    val (verdictTitle, verdictColor, verdictIcon) = when {
        result.outcome == PlacementOutcome.EXACT -> Triple(
            "TELITALÁLAT!",
            VinylGold,
            Icons.Rounded.CheckCircle
        )
        result.outcome == PlacementOutcome.YEAR_TRAP_CLOSE -> Triple(
            "ÉVSZÁM-CSAPDA ±1 ÉV!",
            MintTurntable,
            Icons.Rounded.AutoAwesome
        )
        result.stealSucceeded -> Triple(
            "SIKERES LOPÁS!",
            MintTurntable,
            Icons.Rounded.Bolt
        )
        else -> Triple(
            "ÉGETT KÁRTYA!",
            CoralNeon,
            Icons.Rounded.LocalFireDepartment
        )
    }

    val updatedActive = state.players.find { it.id == result.activePlayerId }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 620.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(2.dp, verdictColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(22.dp)
                ) {
                    SpinningVinylDisc(
                        isSpinning = isThisPlaying,
                        centerLabel = song.year.toString(),
                        accentColor = decadeAccentColor(song.decade),
                        size = 152.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = verdictIcon,
                            contentDescription = null,
                            tint = verdictColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = verdictTitle,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            color = verdictColor
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = song.title,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmCream,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${song.artist} • ${song.year}",
                        style = MaterialTheme.typography.titleMedium,
                        color = decadeAccentColor(song.decade),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = result.explanation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmCream.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Score delta pill
                    val deltaSign = if (result.pointsDelta >= 0) "+" else ""
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = verdictColor.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "${updatedActive?.name ?: "Játékos"}: $deltaSign${result.pointsDelta} pont",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = verdictColor,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quick in-app replay & optional full-track launchers after reveal
                    OutlinedButton(
                        onClick = onToggleAudio,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, decadeAccentColor(song.decade)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = decadeAccentColor(song.decade)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isThisPlaying) "Részlet szüneteltetése" else "Részlet visszahallgatása",
                            color = WarmCream
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MusicService.entries.forEach { service ->
                            val btnColor = when (service) {
                                MusicService.YOUTUBE -> CoralNeon
                                MusicService.SPOTIFY -> MintTurntable
                                MusicService.APPLE_MUSIC -> ElectricViolet
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = btnColor.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        MusicLauncher.launch(context, song, service, preferKaraoke = false)
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = btnColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (service == MusicService.APPLE_MUSIC) "Apple" else service.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmCream
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Artist Bonus Host Toggle
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleArtistBonus)
                    .testTag("artist_bonus_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Előadó és cím bónusz (+1 pt)",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCream
                        )
                        Text(
                            text = "Kapcsold be, ha a játékos bemondta az előadót vagy a dal címét is!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = result.artistBonusAwarded,
                        onCheckedChange = { onToggleArtistBonus() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianCanvas,
                            checkedTrackColor = VinylGold
                        )
                    )
                }
            }
        }

        // Next Turn Button
        item {
            Button(
                onClick = onNextTurn,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VinylGold,
                    contentColor = ObsidianCanvas
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("next_turn_button")
            ) {
                Text(
                    text = if ((updatedActive?.timeline?.size ?: 0) >= state.config.targetCardsToWin || state.deck.isEmpty()) {
                        "Eredményhirdetés"
                    } else {
                        "Következő játékos"
                    },
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
