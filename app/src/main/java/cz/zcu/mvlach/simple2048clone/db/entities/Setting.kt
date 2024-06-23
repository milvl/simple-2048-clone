package cz.zcu.mvlach.simple2048clone.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a setting in the database.
 * Used by database.
 *
 * @param settingName the name of the setting
 * @param settingValue the value of the setting
 */
@Entity
data class Setting(
    @PrimaryKey val settingName: String,
    val settingValue: String
)