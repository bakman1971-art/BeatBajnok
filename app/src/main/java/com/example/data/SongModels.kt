package com.example.data

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val year: Int,
    val decade: Int,
    val tags: List<String>,
    val audioRef: String,
    val hint: String
) {
    val isHungarian: Boolean get() = tags.contains("hungarian")
    val isKaraokeFriendly: Boolean get() = tags.contains("karaoke")
    val decadeLabel: String get() = "${decade}-es évek"
}

enum class DeckOrigin(val label: String, val subtitle: String) {
    MIXED("Vegyes", "Magyar + Nemzetközi"),
    HUNGARIAN("Magyar", "Hazai klasszikusok & új hullám"),
    INTERNATIONAL("Nemzetközi", "Világhírű slágerek")
}

enum class RoundSpecialType(val label: String, val shortDesc: String) {
    NORMAL("Klasszikus kör", "Helyezd el a számot az idővonaladon!"),
    INTRO_DUEL("Intro-párbaj", "Csak az első 3 másodpercet hallgassátok!"),
    INSTRUMENTAL("Hangszeres / Karaoke", "Ének nélkül vagy hangszeres leírással tippeljetek!"),
    YEAR_TRAP("Évszám-csapda", "±1 év tévedés is részpontot érhet!")
}

enum class AppTab(val label: String) {
    GAME("Játék"),
    CATALOG("Katalógus"),
    LEADERBOARD("Ranglista")
}

enum class GamePhase {
    SETUP,
    PASS_CURTAIN,
    PLAYING,
    STEAL_OPPORTUNITY,
    REVEAL,
    FINISHED
}

data class GameConfig(
    val origin: DeckOrigin = DeckOrigin.MIXED,
    val selectedDecades: Set<Int> = emptySet(), // empty = all decades
    val targetCardsToWin: Int = 7,
    val enableIntroDuel: Boolean = true,
    val enableInstrumentalRounds: Boolean = true,
    val enableYearTrap: Boolean = true,
    val enableStealPhase: Boolean = true,
    val startingSwapTokens: Int = 2,
    val startingDoubleTokens: Int = 2,
    val startingStealTokens: Int = 2
)

data class Player(
    val id: Int,
    val name: String,
    val colorIndex: Int,
    val timeline: List<Song> = emptyList(),
    val score: Int = 0,
    val swapTokens: Int = 2,
    val doubleTokens: Int = 2,
    val stealTokens: Int = 2,
    val exactHits: Int = 0,
    val partialHits: Int = 0,
    val stealsWon: Int = 0
)

data class StealAttempt(
    val thiefPlayerId: Int,
    val slotIndex: Int
)

enum class PlacementOutcome {
    EXACT,
    YEAR_TRAP_CLOSE, // within ±1 year of nearest bounding card when timeline ordering was off by 1 year
    BURNED
}

data class RevealResult(
    val song: Song,
    val activePlayerId: Int,
    val chosenSlotIndex: Int,
    val outcome: PlacementOutcome,
    val wasAllIn: Boolean,
    val artistBonusAwarded: Boolean,
    val pointsDelta: Int,
    val cardKeptByActive: Boolean,
    val stealAttempt: StealAttempt? = null,
    val stealSucceeded: Boolean = false,
    val thiefPointsDelta: Int = 0,
    val correctSlotIndex: Int = 0,
    val explanation: String
)

data class GameUiState(
    val activeTab: AppTab = AppTab.GAME,
    val phase: GamePhase = GamePhase.SETUP,
    val config: GameConfig = GameConfig(),
    val allSongs: List<Song> = emptyList(),
    val deck: List<Song> = emptyList(),
    val discardedSongs: List<Song> = emptyList(),
    val players: List<Player> = listOf(
        Player(id = 1, name = "Anna", colorIndex = 0),
        Player(id = 2, name = "Bence", colorIndex = 1),
        Player(id = 3, name = "Csenge", colorIndex = 2)
    ),
    val currentPlayerIndex: Int = 0,
    val roundNumber: Int = 1,
    val currentSong: Song? = null,
    val currentRoundType: RoundSpecialType = RoundSpecialType.NORMAL,
    val selectedSlotIndex: Int? = null,
    val isAllInActive: Boolean = false,
    val artistGuessConfirmed: Boolean = false,
    val stealAttempt: StealAttempt? = null,
    val selectingStealForPlayerId: Int? = null,
    val revealResult: RevealResult? = null,
    val winnerPlayerId: Int? = null,
    val isSoundMuted: Boolean = false,
    val isSpoilerMaskedInCatalog: Boolean = true,
    val catalogOriginFilter: DeckOrigin = DeckOrigin.MIXED,
    val catalogDecadeFilter: Int? = null,
    val catalogSearchQuery: String = "",
    val timerTotalSeconds: Int = 15,
    val timerRemainingSeconds: Int = 15,
    val isTimerRunning: Boolean = false,
    val hasLaunchedExternalAudio: Boolean = false,
    val showRulesSheet: Boolean = false,
    val showQuitConfirmDialog: Boolean = false,
    val statusMessage: String? = null
) {
    val activePlayer: Player? get() = players.getOrNull(currentPlayerIndex)
    val matchingDeckCount: Int
        get() = allSongs.count { song ->
            val originOk = when (config.origin) {
                DeckOrigin.MIXED -> true
                DeckOrigin.HUNGARIAN -> song.isHungarian
                DeckOrigin.INTERNATIONAL -> !song.isHungarian
            }
            val decadeOk = config.selectedDecades.isEmpty() || config.selectedDecades.contains(song.decade)
            originOk && decadeOk
        }
}
