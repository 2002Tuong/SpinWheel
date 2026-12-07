package com.example.party.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PartyLogicTest {

    @Test
    fun `teams are balanced and keep every player`() {
        val players = (1..11).map { "P$it" }
        for (teamCount in 1..6) {
            val teams = splitIntoTeams(players, teamCount, Random(42))
            assertEquals(teamCount, teams.size)
            assertEquals(players.sorted(), teams.flatten().sorted())
            val sizes = teams.map { it.size }
            assertTrue("sizes $sizes", sizes.max() - sizes.min() <= 1)
        }
    }

    @Test
    fun `dice are always between 1 and 6`() {
        val rolls = rollDice(10_000, Random(1))
        assertTrue(rolls.all { it in 1..6 })
        assertEquals(setOf(1, 2, 3, 4, 5, 6), rolls.toSet())
    }

    @Test
    fun `deck does not repeat before it is exhausted`() {
        val truths = listOf("a", "b", "c")
        val deck = TruthOrDareDeck(truths = truths, dares = listOf("x"), random = Random(7))
        val firstRound = List(3) { deck.draw(TruthOrDareKind.Truth) }
        assertEquals(truths.sorted(), firstRound.sorted())
        // Next draw starts a new shuffled round
        assertTrue(deck.draw(TruthOrDareKind.Truth) in truths)
    }

    @Test
    fun `coin produces both sides`() {
        val random = Random(3)
        val sides = List(100) { flipCoin(random) }.toSet()
        assertEquals(setOf(CoinSide.Heads, CoinSide.Tails), sides)
    }
}
