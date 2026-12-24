package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppTab
import com.example.data.DeckOrigin
import com.example.data.GameConfig
import com.example.data.GamePhase
import com.example.data.GameUiState
import com.example.data.MatchHistoryEntity
import com.example.data.PlacementOutcome
import com.example.data.Player
import com.example.data.RevealResult
import com.example.data.RoundSpecialType
import com.example.data.Song
import com.example.data.SongRepository
import com.example.data.StealAttempt
import com.example.util.AudioPlaybackState
import com.example.util.InAppAudioPlayer
import com.example.util.SoundCuePlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SongRepository(application)
    private val historyDao = AppDatabase.getInstance(application).matchHistoryDao()
    private val soundCue = SoundCuePlayer()
    private val audioPlayer = InAppAudioPlayer(viewModelScope)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    val matchHistory: StateFlow<List<MatchHistoryEntity>> = historyDao.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var timerJob: Job? = null
    private var nextPlayerId = 4

    init {
        val loadedSongs = runCatching { repository.loadSongs() }.getOrDefault(emptyList())
        _uiState.update { it.copy(allSongs = loadedSongs) }
    }

    // --- Navigation & Shell ---

    fun selectTab(tab: AppTab) {
        if (_uiState.value.activeTab != tab) {
            audioPlayer.pause()
        }
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isSoundMuted
        if (nextMuted) {
            audioPlayer.pause()
        }
        _uiState.update { it.copy(isSoundMuted = nextMuted) }
    }

    fun toggleCurrentSongAudio() {
        val state = _uiState.value
        val song = state.currentSong ?: return
        audioPlayer.playOrToggle(song, clipLimitSeconds = state.timerTotalSeconds)
    }

    fun replayCurrentSongAudio() {
        val state = _uiState.value
        val song = state.currentSong ?: return
        audioPlayer.replay(song, clipLimitSeconds = state.timerTotalSeconds)
    }

    fun toggleCatalogSongPreview(song: Song) {
        audioPlayer.playOrToggle(song, clipLimitSeconds = 30)
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    fun setRulesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showRulesSheet = visible) }
    }

    fun setQuitDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showQuitConfirmDialog = visible) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    // --- Catalog Filters ---

    fun setCatalogOriginFilter(origin: DeckOrigin) {
        _uiState.update { it.copy(catalogOriginFilter = origin) }
    }

    fun setCatalogDecadeFilter(decade: Int?) {
        _uiState.update { it.copy(catalogDecadeFilter = decade) }
    }

    fun setCatalogSearchQuery(query: String) {
        _uiState.update { it.copy(catalogSearchQuery = query) }
    }

    fun toggleCatalogSpoilerMask() {
        _uiState.update { it.copy(isSpoilerMaskedInCatalog = !it.isSpoilerMaskedInCatalog) }
    }

    // --- History ---

    fun clearMatchHistory() {
        viewModelScope.launch {
            historyDao.clearAll()
        }
    }

    // --- Setup & Config ---

    fun updateOrigin(origin: DeckOrigin) {
        _uiState.update { it.copy(config = it.config.copy(origin = origin)) }
    }

    fun toggleDecade(decade: Int) {
        _uiState.update { state ->
            val current = state.config.selectedDecades
            val updated = if (current.contains(decade)) current - decade else current + decade
            state.copy(config = state.config.copy(selectedDecades = updated))
        }
    }

    fun clearDecades() {
        _uiState.update { it.copy(config = it.config.copy(selectedDecades = emptySet())) }
    }

    fun updateTargetCards(count: Int) {
        _uiState.update { it.copy(config = it.config.copy(targetCardsToWin = count.coerceIn(3, 12))) }
    }

    fun toggleIntroDuel() {
        _uiState.update { it.copy(config = it.config.copy(enableIntroDuel = !it.config.enableIntroDuel)) }
    }

    fun toggleInstrumentalRounds() {
        _uiState.update { it.copy(config = it.config.copy(enableInstrumentalRounds = !it.config.enableInstrumentalRounds)) }
    }

    fun toggleYearTrap() {
        _uiState.update { it.copy(config = it.config.copy(enableYearTrap = !it.config.enableYearTrap)) }
    }

    fun toggleStealPhase() {
        _uiState.update { it.copy(config = it.config.copy(enableStealPhase = !it.config.enableStealPhase)) }
    }

    fun addPlayer() {
        _uiState.update { state ->
            if (state.players.size >= 6) return@update state
            val defaults = listOf("Dávid", "Eszter", "Feri", "Gabi", "Hanna", "Imre")
            val name = defaults.firstOrNull { d -> state.players.none { it.name.equals(d, true) } }
                ?: "Játékos ${state.players.size + 1}"
            val newPlayer = Player(
                id = nextPlayerId++,
                name = name,
                colorIndex = state.players.size % 6
            )
            state.copy(players = state.players + newPlayer)
        }
    }

    fun removePlayer(playerId: Int) {
        _uiState.update { state ->
            if (state.players.size <= 2) return@update state
            state.copy(players = state.players.filterNot { it.id == playerId })
        }
    }

    fun renamePlayer(playerId: Int, newName: String) {
        val cleaned = newName.take(18)
        _uiState.update { state ->
            state.copy(
                players = state.players.map {
                    if (it.id == playerId) it.copy(name = cleaned) else it
                }
            )
        }
    }

    // --- Game Start & Rematch ---

    fun startNewGame() {
        stopTimer()
        audioPlayer.stop()
        _uiState.update { state ->
            val sanitizedPlayers = state.players.mapIndexed { idx, p ->
                val displayName = p.name.trim().ifEmpty { "Játékos ${idx + 1}" }
                Player(
                    id = p.id,
                    name = displayName,
                    colorIndex = idx % 6,
                    timeline = emptyList(),
                    score = 0,
                    swapTokens = state.config.startingSwapTokens,
                    doubleTokens = state.config.startingDoubleTokens,
                    stealTokens = state.config.startingStealTokens
                )
            }

            val shuffledDeck = repository.filterForConfig(state.allSongs, state.config).toMutableList()
            val minNeeded = sanitizedPlayers.size + 3
            if (shuffledDeck.size < minNeeded) {
                return@update state.copy(
                    statusMessage = "Túl kevés dal ehhez a szűrőhöz (${shuffledDeck.size} db). Válassz több évtizedet!"
                )
            }

            // Deal 1 anchor card to each player so everyone starts with a reference point
            val seededPlayers = sanitizedPlayers.map { player ->
                val starter = shuffledDeck.removeAt(0)
                player.copy(timeline = listOf(starter))
            }

            val firstSong = shuffledDeck.removeAt(0)
            val roundType = pickRoundType(roundNumber = 1, song = firstSong, config = state.config)
            val timerSec = if (roundType == RoundSpecialType.INTRO_DUEL) 3 else 30

            audioPlayer.preloadSong(firstSong)

            state.copy(
                activeTab = AppTab.GAME,
                phase = GamePhase.PASS_CURTAIN,
                players = seededPlayers,
                deck = shuffledDeck,
                discardedSongs = emptyList(),
                currentPlayerIndex = 0,
                roundNumber = 1,
                currentSong = firstSong,
                currentRoundType = roundType,
                selectedSlotIndex = null,
                isAllInActive = false,
                artistGuessConfirmed = false,
                stealAttempt = null,
                selectingStealForPlayerId = null,
                revealResult = null,
                winnerPlayerId = null,
                timerTotalSeconds = timerSec,
                timerRemainingSeconds = timerSec,
                isTimerRunning = false,
                hasLaunchedExternalAudio = false,
                showQuitConfirmDialog = false,
                statusMessage = null
            )
        }
    }

    fun returnToSetup() {
        stopTimer()
        audioPlayer.stop()
        _uiState.update { state ->
            state.copy(
                phase = GamePhase.SETUP,
                showQuitConfirmDialog = false,
                currentSong = null,
                revealResult = null,
                winnerPlayerId = null,
                stealAttempt = null,
                selectingStealForPlayerId = null,
                selectedSlotIndex = null,
                isAllInActive = false,
                artistGuessConfirmed = false
            )
        }
    }

    fun revealTurnFromCurtain() {
        val state = _uiState.value
        _uiState.update { it.copy(phase = GamePhase.PLAYING) }
        val song = state.currentSong
        if (song != null && !state.isSoundMuted) {
            audioPlayer.playOrToggle(song, clipLimitSeconds = state.timerTotalSeconds)
        }
    }

    // --- Active Turn Actions ---

    fun selectSlot(slotIndex: Int) {
        _uiState.update { state ->
            val maxSlot = state.activePlayer?.timeline?.size ?: 0
            state.copy(selectedSlotIndex = slotIndex.coerceIn(0, maxSlot))
        }
    }

    fun toggleAllIn() {
        _uiState.update { state ->
            val player = state.activePlayer ?: return@update state
            if (!state.isAllInActive && player.doubleTokens <= 0) {
                return@update state.copy(statusMessage = "Nincs több Duplázás zsetonod!")
            }
            state.copy(isAllInActive = !state.isAllInActive)
        }
    }

    fun useSwapToken() {
        stopTimer()
        audioPlayer.stop()
        _uiState.update { state ->
            val player = state.activePlayer ?: return@update state
            if (player.swapTokens <= 0) {
                return@update state.copy(statusMessage = "Nincs több Csere zsetonod!")
            }
            if (state.deck.isEmpty()) {
                return@update state.copy(statusMessage = "Elfogyott a pakli, már nem lehet cserélni!")
            }
            val oldSong = state.currentSong
            val mutableDeck = state.deck.toMutableList()
            val newSong = mutableDeck.removeAt(0)
            val newDiscard = if (oldSong != null) state.discardedSongs + oldSong else state.discardedSongs
            val updatedPlayers = state.players.map {
                if (it.id == player.id) it.copy(swapTokens = it.swapTokens - 1) else it
            }
            val roundType = pickRoundType(state.roundNumber, newSong, state.config)
            val timerSec = if (roundType == RoundSpecialType.INTRO_DUEL) 3 else 30

            if (!state.isSoundMuted) {
                audioPlayer.playOrToggle(newSong, clipLimitSeconds = timerSec)
            } else {
                audioPlayer.preloadSong(newSong)
            }

            state.copy(
                players = updatedPlayers,
                deck = mutableDeck,
                discardedSongs = newDiscard,
                currentSong = newSong,
                currentRoundType = roundType,
                selectedSlotIndex = null,
                timerTotalSeconds = timerSec,
                timerRemainingSeconds = timerSec,
                isTimerRunning = false,
                hasLaunchedExternalAudio = false,
                statusMessage = "Új szám húzva! (-1 Csere zseton)"
            )
        }
    }

    fun markExternalAudioLaunched() {
        _uiState.update { it.copy(hasLaunchedExternalAudio = true) }
    }

    fun setTimerPreset(seconds: Int) {
        stopTimer()
        audioPlayer.updateClipLimit(seconds)
        _uiState.update {
            it.copy(
                timerTotalSeconds = seconds,
                timerRemainingSeconds = seconds,
                isTimerRunning = false
            )
        }
    }

    fun toggleTimer() {
        val current = _uiState.value
        if (current.isTimerRunning) {
            stopTimer()
            return
        }
        val startSeconds = if (current.timerRemainingSeconds <= 0) current.timerTotalSeconds else current.timerRemainingSeconds
        _uiState.update {
            it.copy(timerRemainingSeconds = startSeconds, isTimerRunning = true)
        }
        timerJob = viewModelScope.launch {
            var remaining = startSeconds
            while (remaining > 0) {
                if (remaining <= 3) {
                    soundCue.playTick(_uiState.value.isSoundMuted)
                }
                delay(1000L)
                remaining -= 1
                _uiState.update { it.copy(timerRemainingSeconds = remaining) }
            }
            soundCue.playTimeUp(_uiState.value.isSoundMuted)
            _uiState.update { it.copy(isTimerRunning = false) }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isTimerRunning = false) }
    }

    // --- Lock-in & Steal Opportunity ---

    fun lockInPlacement() {
        stopTimer()
        val state = _uiState.value
        val active = state.activePlayer ?: return
        if (state.selectedSlotIndex == null) {
            _uiState.update { it.copy(statusMessage = "Előbb válassz egy helyet az idővonalon!") }
            return
        }

        val eligibleThieves = state.players.filter { it.id != active.id && it.stealTokens > 0 }
        if (state.config.enableStealPhase && eligibleThieves.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    phase = GamePhase.STEAL_OPPORTUNITY,
                    stealAttempt = null,
                    selectingStealForPlayerId = null
                )
            }
        } else {
            resolveTurn(stealAttempt = null)
        }
    }

    fun beginStealSelection(thiefPlayerId: Int) {
        _uiState.update { it.copy(selectingStealForPlayerId = thiefPlayerId) }
    }

    fun cancelStealSelection() {
        _uiState.update { it.copy(selectingStealForPlayerId = null) }
    }

    fun submitStealAttempt(thiefPlayerId: Int, slotIndex: Int) {
        val attempt = StealAttempt(thiefPlayerId = thiefPlayerId, slotIndex = slotIndex)
        resolveTurn(stealAttempt = attempt)
    }

    fun skipStealAndReveal() {
        resolveTurn(stealAttempt = null)
    }

    private fun resolveTurn(stealAttempt: StealAttempt?) {
        val state = _uiState.value
        val song = state.currentSong ?: return
        val active = state.activePlayer ?: return
        val slot = state.selectedSlotIndex ?: return

        val evaluation = evaluatePlacement(
            timeline = active.timeline,
            songYear = song.year,
            chosenSlot = slot,
            allowYearTrap = state.config.enableYearTrap || state.currentRoundType == RoundSpecialType.YEAR_TRAP
        )

        val wasAllIn = state.isAllInActive
        val basePoints = when (evaluation.outcome) {
            PlacementOutcome.EXACT -> if (wasAllIn) 4 else 2
            PlacementOutcome.YEAR_TRAP_CLOSE -> if (wasAllIn) 2 else 1
            PlacementOutcome.BURNED -> if (wasAllIn) -1 else 0
        }

        val cardKeptByActive = evaluation.outcome != PlacementOutcome.BURNED

        var stealSucceeded = false
        var thiefDelta = 0
        val thiefPlayer = stealAttempt?.let { attempt -> state.players.find { it.id == attempt.thiefPlayerId } }

        if (stealAttempt != null && thiefPlayer != null && !cardKeptByActive) {
            val thiefCheck = evaluatePlacement(
                timeline = active.timeline,
                songYear = song.year,
                chosenSlot = stealAttempt.slotIndex,
                allowYearTrap = false
            )
            if (thiefCheck.outcome == PlacementOutcome.EXACT) {
                stealSucceeded = true
                thiefDelta = 2
            }
        }

        val explanation = when {
            evaluation.outcome == PlacementOutcome.EXACT && wasAllIn ->
                "Briliáns! Duplázott telitalálat (+4 pont)."
            evaluation.outcome == PlacementOutcome.EXACT ->
                "Pontos időrend! A kártya felkerül az idővonaladra."
            evaluation.outcome == PlacementOutcome.YEAR_TRAP_CLOSE ->
                "Évszám-csapda mentés! Mindössze 1 évvel tér el a szomszédos kártyától (+${basePoints} pont)."
            stealSucceeded && thiefPlayer != null ->
                "Elégett! ${thiefPlayer.name} sikeresen ellopta a kártyát (+2 pont)."
            stealAttempt != null && thiefPlayer != null ->
                "Elégett! ${thiefPlayer.name} lopási kísérlete sem jött be."
            wasAllIn ->
                "Égett kártya! A Duplázás miatt -1 pont."
            else ->
                "Sajnos nem jó helyre került. A kártya elégett!"
        }

        val updatedPlayers = state.players.map { player ->
            when (player.id) {
                active.id -> {
                    val newTimeline = if (cardKeptByActive) {
                        (player.timeline + song).sortedBy { it.year }
                    } else {
                        player.timeline
                    }
                    player.copy(
                        timeline = newTimeline,
                        score = (player.score + basePoints).coerceAtLeast(0),
                        doubleTokens = if (wasAllIn) (player.doubleTokens - 1).coerceAtLeast(0) else player.doubleTokens,
                        exactHits = player.exactHits + if (evaluation.outcome == PlacementOutcome.EXACT) 1 else 0,
                        partialHits = player.partialHits + if (evaluation.outcome == PlacementOutcome.YEAR_TRAP_CLOSE) 1 else 0
                    )
                }
                stealAttempt?.thiefPlayerId -> {
                    val newTimeline = if (stealSucceeded) {
                        (player.timeline + song).sortedBy { it.year }
                    } else {
                        player.timeline
                    }
                    player.copy(
                        timeline = newTimeline,
                        score = player.score + thiefDelta,
                        stealTokens = (player.stealTokens - 1).coerceAtLeast(0),
                        stealsWon = player.stealsWon + if (stealSucceeded) 1 else 0
                    )
                }
                else -> player
            }
        }

        val result = RevealResult(
            song = song,
            activePlayerId = active.id,
            chosenSlotIndex = slot,
            outcome = evaluation.outcome,
            wasAllIn = wasAllIn,
            artistBonusAwarded = false,
            pointsDelta = basePoints,
            cardKeptByActive = cardKeptByActive,
            stealAttempt = stealAttempt,
            stealSucceeded = stealSucceeded,
            thiefPointsDelta = thiefDelta,
            correctSlotIndex = evaluation.correctSlotIndex,
            explanation = explanation
        )

        if (evaluation.outcome == PlacementOutcome.BURNED && !stealSucceeded) {
            soundCue.playBurn(state.isSoundMuted)
        } else {
            soundCue.playSuccess(state.isSoundMuted)
        }

        _uiState.update {
            it.copy(
                phase = GamePhase.REVEAL,
                players = updatedPlayers,
                stealAttempt = stealAttempt,
                selectingStealForPlayerId = null,
                artistGuessConfirmed = false,
                revealResult = result,
                discardedSongs = if (!cardKeptByActive && !stealSucceeded) it.discardedSongs + song else it.discardedSongs
            )
        }
    }

    fun toggleArtistBonus() {
        _uiState.update { state ->
            val currentReveal = state.revealResult ?: return@update state
            val newConfirmed = !currentReveal.artistBonusAwarded
            val delta = if (newConfirmed) 1 else -1
            val updatedPlayers = state.players.map { p ->
                if (p.id == currentReveal.activePlayerId) {
                    p.copy(score = (p.score + delta).coerceAtLeast(0))
                } else {
                    p
                }
            }
            state.copy(
                players = updatedPlayers,
                artistGuessConfirmed = newConfirmed,
                revealResult = currentReveal.copy(
                    artistBonusAwarded = newConfirmed,
                    pointsDelta = currentReveal.pointsDelta + delta
                )
            )
        }
    }

    fun advanceToNextTurn() {
        stopTimer()
        audioPlayer.stop()
        val state = _uiState.value
        val target = state.config.targetCardsToWin
        val winnerByCards = state.players
            .filter { it.timeline.size >= target }
            .maxWithOrNull(compareBy<Player> { it.timeline.size }.thenBy { it.score })

        if (winnerByCards != null || state.deck.isEmpty()) {
            val winner = winnerByCards ?: state.players.maxWithOrNull(
                compareBy<Player> { it.score }.thenBy { it.timeline.size }
            )
            saveMatchHistory(winner, state)
            _uiState.update {
                it.copy(
                    phase = GamePhase.FINISHED,
                    winnerPlayerId = winner?.id
                )
            }
            return
        }

        val mutableDeck = state.deck.toMutableList()
        val nextSong = mutableDeck.removeAt(0)
        val nextPlayerIdx = (state.currentPlayerIndex + 1) % state.players.size
        val nextRound = if (nextPlayerIdx == 0) state.roundNumber + 1 else state.roundNumber
        val nextRoundType = pickRoundType(nextRound, nextSong, state.config)
        val timerSec = if (nextRoundType == RoundSpecialType.INTRO_DUEL) 3 else 30

        audioPlayer.preloadSong(nextSong)

        _uiState.update {
            it.copy(
                phase = GamePhase.PASS_CURTAIN,
                deck = mutableDeck,
                currentPlayerIndex = nextPlayerIdx,
                roundNumber = nextRound,
                currentSong = nextSong,
                currentRoundType = nextRoundType,
                selectedSlotIndex = null,
                isAllInActive = false,
                artistGuessConfirmed = false,
                stealAttempt = null,
                selectingStealForPlayerId = null,
                revealResult = null,
                timerTotalSeconds = timerSec,
                timerRemainingSeconds = timerSec,
                isTimerRunning = false,
                hasLaunchedExternalAudio = false
            )
        }
    }

    private fun saveMatchHistory(winner: Player?, state: GameUiState) {
        if (winner == null) return
        val standings = state.players
            .sortedWith(compareByDescending<Player> { it.score }.thenByDescending { it.timeline.size })
            .joinToString(" • ") { "${it.name} (${it.score} pt)" }
        viewModelScope.launch {
            historyDao.insertMatch(
                MatchHistoryEntity(
                    winnerName = winner.name,
                    winnerScore = winner.score,
                    winnerCards = winner.timeline.size,
                    playerCount = state.players.size,
                    originLabel = state.config.origin.label,
                    roundCount = state.roundNumber,
                    standingsSummary = standings
                )
            )
        }
    }

    private fun pickRoundType(roundNumber: Int, song: Song, config: GameConfig): RoundSpecialType {
        if (roundNumber == 1) return RoundSpecialType.NORMAL
        val pool = buildList {
            add(RoundSpecialType.NORMAL)
            add(RoundSpecialType.NORMAL)
            if (config.enableIntroDuel) add(RoundSpecialType.INTRO_DUEL)
            if (config.enableInstrumentalRounds && song.isKaraokeFriendly) add(RoundSpecialType.INSTRUMENTAL)
            if (config.enableYearTrap) add(RoundSpecialType.YEAR_TRAP)
        }
        return pool[song.id.hashCode().let { abs(it + roundNumber) } % pool.size]
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        audioPlayer.release()
        soundCue.release()
    }

    companion object {
        data class PlacementEvaluation(
            val outcome: PlacementOutcome,
            val correctSlotIndex: Int
        )

        fun evaluatePlacement(
            timeline: List<Song>,
            songYear: Int,
            chosenSlot: Int,
            allowYearTrap: Boolean
        ): PlacementEvaluation {
            val sorted = timeline.sortedBy { it.year }
            val safeSlot = chosenSlot.coerceIn(0, sorted.size)
            val leftYear = sorted.getOrNull(safeSlot - 1)?.year
            val rightYear = sorted.getOrNull(safeSlot)?.year

            val leftOk = leftYear == null || songYear >= leftYear
            val rightOk = rightYear == null || songYear <= rightYear

            val correctSlot = sorted.indexOfFirst { it.year >= songYear }.let {
                if (it == -1) sorted.size else it
            }

            if (leftOk && rightOk) {
                return PlacementEvaluation(PlacementOutcome.EXACT, correctSlot)
            }

            if (allowYearTrap) {
                val leftDiff = if (leftYear != null && songYear < leftYear) leftYear - songYear else Int.MAX_VALUE
                val rightDiff = if (rightYear != null && songYear > rightYear) songYear - rightYear else Int.MAX_VALUE
                val minViolation = minOf(leftDiff, rightDiff)
                if (minViolation <= 1) {
                    return PlacementEvaluation(PlacementOutcome.YEAR_TRAP_CLOSE, correctSlot)
                }
            }

            return PlacementEvaluation(PlacementOutcome.BURNED, correctSlot)
        }
    }
}
