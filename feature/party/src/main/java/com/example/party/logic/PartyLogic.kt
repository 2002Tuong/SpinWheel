package com.example.party.logic

import kotlin.random.Random

/**
 * Pure game logic for the party games. Kept free of Android/Compose so it is unit-testable.
 */

/**
 * Splits [players] into [teamCount] teams as evenly as possible (sizes differ by at most one).
 * Players are shuffled first, then dealt round-robin like cards.
 */
fun splitIntoTeams(players: List<String>, teamCount: Int, random: Random = Random.Default): List<List<String>> {
    require(teamCount >= 1) { "teamCount must be at least 1" }
    val teams = List(teamCount) { mutableListOf<String>() }
    players.shuffled(random).forEachIndexed { index, player -> teams[index % teamCount].add(player) }
    return teams
}

/** Rolls [count] six-sided dice. */
fun rollDice(count: Int, random: Random = Random.Default): List<Int> =
    List(count) { random.nextInt(1, 7) }

enum class CoinSide { Heads, Tails }

fun flipCoin(random: Random = Random.Default): CoinSide =
    if (random.nextBoolean()) CoinSide.Heads else CoinSide.Tails

enum class TruthOrDareKind { Truth, Dare }

/**
 * A deck that never repeats a card until every card of that kind has been drawn,
 * then reshuffles. Avoids the "same question again" feeling of pure random picks.
 */
class TruthOrDareDeck(
    private val truths: List<String> = DefaultTruths,
    private val dares: List<String> = DefaultDares,
    private val random: Random = Random.Default,
) {
    private val remainingTruths = ArrayDeque<String>()
    private val remainingDares = ArrayDeque<String>()

    init {
        require(truths.isNotEmpty() && dares.isNotEmpty()) { "Deck needs at least one truth and one dare" }
    }

    fun draw(kind: TruthOrDareKind): String {
        val (pile, source) = when (kind) {
            TruthOrDareKind.Truth -> remainingTruths to truths
            TruthOrDareKind.Dare -> remainingDares to dares
        }
        if (pile.isEmpty()) pile.addAll(source.shuffled(random))
        return pile.removeFirst()
    }

    companion object {
        val DefaultTruths = listOf(
            "What is your biggest fear?",
            "Who here would you call first in an emergency?",
            "What is the most embarrassing thing in your search history?",
            "What is a secret talent nobody here knows about?",
            "Have you ever pretended to be sick to skip something?",
            "What is the worst gift you have ever received?",
            "Who was your first crush?",
            "What is the silliest thing you are afraid of?",
            "If you could swap lives with someone here for a day, who would it be?",
            "What is the last lie you told?",
            "What is your most-played song right now?",
            "What is the weirdest dream you remember?",
            "Which app do you waste the most time on?",
            "What is one thing you would change about yourself?",
            "What is the most childish thing you still do?",
            "Have you ever laughed at the wrong moment?",
            "What is your guilty-pleasure TV show?",
            "What was your most awkward moment at school or work?",
            "What is the strangest food you secretly like?",
            "If you had to delete all apps but three, which would you keep?",
        )

        val DefaultDares = listOf(
            "Do 10 push-ups.",
            "Sing the chorus of any song for 15 seconds.",
            "Talk in a robot voice until your next turn.",
            "Show the last photo in your gallery.",
            "Do your best impression of someone in the room.",
            "Dance with no music for 20 seconds.",
            "Let the group pick a new profile picture for you for an hour.",
            "Say the alphabet backwards as fast as you can.",
            "Speak only in questions until your next turn.",
            "Balance a spoon on your nose for 10 seconds.",
            "Tell a joke. If nobody laughs, do another dare.",
            "Hold a plank for 30 seconds.",
            "Text a friend: \"I just had the best idea ever\" and nothing else.",
            "Do your best animal impression and let others guess.",
            "Draw a portrait of the player on your left in 30 seconds.",
            "Walk like a model across the room.",
            "Say something nice about every player.",
            "Make a funny face and keep it for 10 seconds.",
            "Let the person on your right tickle you for 5 seconds.",
            "Speak with an accent of the group's choice until your next turn.",
        )
    }
}
