package cz.zcu.mvlach.simple2048clone.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a leaderboard entry.
 *
 * @param id the id of the entry
 * @param playerName the name of the player
 * @param score the score of the player
 * @param targetScore the target score of the game
 */
@Entity
data class LeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val score: Int,
    val targetScore: Int
)