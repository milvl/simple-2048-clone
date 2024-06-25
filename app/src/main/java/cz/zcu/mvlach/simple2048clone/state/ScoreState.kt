package cz.zcu.mvlach.simple2048clone.state

/**
 * Data class representing the current state of the score.
 *
 * @param score the current score
 * @param bestScore the best score
 */
data class ScoreState(
    val score: Int = 0,
    val bestScore: Int = 0,
)