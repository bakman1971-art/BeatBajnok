package com.example

import com.example.data.PlacementOutcome
import com.example.data.Song
import com.example.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineScoringTest {
    private val s1975 = Song("1", "Bohemian Rhapsody", "Queen", 1975, 1970, listOf("international"), "", "")
    private val s1983 = Song("2", "Holnap hajnalig", "Neoton", 1983, 1980, listOf("hungarian"), "", "")
    private val s1995 = Song("3", "Wonderwall", "Oasis", 1995, 1990, listOf("international"), "", "")
    private val timeline = listOf(s1975, s1983, s1995)

    @Test
    fun exactPlacementBetweenCards() {
        val result = GameViewModel.evaluatePlacement(timeline, songYear = 1989, chosenSlot = 2, allowYearTrap = true)
        assertEquals(PlacementOutcome.EXACT, result.outcome)
        assertEquals(2, result.correctSlotIndex)
    }

    @Test
    fun sameYearTieAcceptedOnEitherSide() {
        val leftTie = GameViewModel.evaluatePlacement(timeline, songYear = 1983, chosenSlot = 1, allowYearTrap = false)
        val rightTie = GameViewModel.evaluatePlacement(timeline, songYear = 1983, chosenSlot = 2, allowYearTrap = false)
        assertEquals(PlacementOutcome.EXACT, leftTie.outcome)
        assertEquals(PlacementOutcome.EXACT, rightTie.outcome)
    }

    @Test
    fun yearTrapRescuesOneYearMiss() {
        val result = GameViewModel.evaluatePlacement(timeline, songYear = 1982, chosenSlot = 2, allowYearTrap = true)
        assertEquals(PlacementOutcome.YEAR_TRAP_CLOSE, result.outcome)
    }

    @Test
    fun farMissBurnsCard() {
        val result = GameViewModel.evaluatePlacement(timeline, songYear = 2019, chosenSlot = 0, allowYearTrap = true)
        assertEquals(PlacementOutcome.BURNED, result.outcome)
    }
}
