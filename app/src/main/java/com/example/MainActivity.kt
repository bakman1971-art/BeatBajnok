package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.GamePhase
import com.example.ui.components.QuitGameDialog
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VinylGold
import com.example.ui.theme.VinylGoldSoft
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MyApplicationTheme {
                UtemIdoApp()
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun UtemIdoApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val history by viewModel.matchHistory.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val isInActiveMatch = state.activeTab == AppTab.GAME && state.phase != GamePhase.SETUP
    val navItems = remember {
        listOf(
            NavItem(AppTab.GAME, Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
            NavItem(AppTab.CATALOG, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic),
            NavItem(AppTab.LEADERBOARD, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
        )
    }

    // Back gesture handling for non-home tabs and active matches
    BackHandler(enabled = state.activeTab != AppTab.GAME || isInActiveMatch) {
        when {
            state.activeTab != AppTab.GAME -> viewModel.selectTab(AppTab.GAME)
            state.phase == GamePhase.FINISHED -> viewModel.returnToSetup()
            state.phase != GamePhase.SETUP -> viewModel.setQuitDialogVisible(true)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianCanvas, VelvetSurface, ObsidianCanvas)
                )
            )
    ) {
        val useSideRail = maxWidth >= 720.dp && !isInActiveMatch

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isInActiveMatch && !useSideRail) {
                    NavigationBar(
                        containerColor = VelvetSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { item ->
                            val selected = state.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label
                                    )
                                },
                                label = { Text(item.tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = VinylGold,
                                    selectedTextColor = VinylGold,
                                    indicatorColor = VinylGoldSoft,
                                    unselectedIconColor = MutedLavender,
                                    unselectedTextColor = MutedLavender
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useSideRail) {
                    NavigationRail(
                        containerColor = VelvetSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        navItems.forEach { item ->
                            val selected = state.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label
                                    )
                                },
                                label = { Text(item.tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VinylGold,
                                    selectedTextColor = VinylGold,
                                    indicatorColor = VinylGoldSoft,
                                    unselectedIconColor = MutedLavender,
                                    unselectedTextColor = MutedLavender
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (state.activeTab) {
                        AppTab.GAME -> when (state.phase) {
                            GamePhase.SETUP -> SetupScreen(
                                state = state,
                                onAddPlayer = viewModel::addPlayer,
                                onRemovePlayer = viewModel::removePlayer,
                                onRenamePlayer = viewModel::renamePlayer,
                                onSelectOrigin = viewModel::updateOrigin,
                                onToggleDecade = viewModel::toggleDecade,
                                onClearDecades = viewModel::clearDecades,
                                onSelectTargetCards = viewModel::updateTargetCards,
                                onToggleIntroDuel = viewModel::toggleIntroDuel,
                                onToggleInstrumental = viewModel::toggleInstrumentalRounds,
                                onToggleYearTrap = viewModel::toggleYearTrap,
                                onToggleStealPhase = viewModel::toggleStealPhase,
                                onOpenRules = { viewModel.setRulesSheetVisible(true) },
                                onStartGame = viewModel::startNewGame
                            )
                            GamePhase.FINISHED -> ResultsScreen(
                                state = state,
                                onRematch = viewModel::startNewGame,
                                onBackToSetup = viewModel::returnToSetup
                            )
                            else -> GameplayScreen(
                                state = state,
                                audioState = audioState,
                                onRevealFromCurtain = viewModel::revealTurnFromCurtain,
                                onSelectSlot = viewModel::selectSlot,
                                onToggleAllIn = viewModel::toggleAllIn,
                                onUseSwap = viewModel::useSwapToken,
                                onSetTimerPreset = viewModel::setTimerPreset,
                                onToggleAudio = viewModel::toggleCurrentSongAudio,
                                onReplayAudio = viewModel::replayCurrentSongAudio,
                                onLockIn = viewModel::lockInPlacement,
                                onBeginSteal = viewModel::beginStealSelection,
                                onCancelSteal = viewModel::cancelStealSelection,
                                onSubmitSteal = viewModel::submitStealAttempt,
                                onSkipSteal = viewModel::skipStealAndReveal,
                                onToggleArtistBonus = viewModel::toggleArtistBonus,
                                onNextTurn = viewModel::advanceToNextTurn,
                                onToggleMute = viewModel::toggleMute,
                                onRequestQuit = { viewModel.setQuitDialogVisible(true) }
                            )
                        }
                        AppTab.CATALOG -> CatalogScreen(
                            state = state,
                            audioState = audioState,
                            onOriginChange = viewModel::setCatalogOriginFilter,
                            onDecadeChange = viewModel::setCatalogDecadeFilter,
                            onSearchChange = viewModel::setCatalogSearchQuery,
                            onToggleSpoilerMask = viewModel::toggleCatalogSpoilerMask,
                            onToggleSongPreview = viewModel::toggleCatalogSongPreview
                        )
                        AppTab.LEADERBOARD -> LeaderboardScreen(
                            history = history,
                            onClearHistory = viewModel::clearMatchHistory
                        )
                    }
                }
            }
        }
    }

    if (state.showRulesSheet) {
        RulesBottomSheet(onDismiss = { viewModel.setRulesSheetVisible(false) })
    }

    if (state.showQuitConfirmDialog) {
        QuitGameDialog(
            onConfirmQuit = viewModel::returnToSetup,
            onDismiss = { viewModel.setQuitDialogVisible(false) }
        )
    }
}
