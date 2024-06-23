package cz.zcu.mvlach.simple2048clone.viewmodel

import GameViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cz.zcu.mvlach.simple2048clone.db.AppDatabase
import cz.zcu.mvlach.simple2048clone.constants.DBSettingsLabels

/**
 * Factory for creating GameViewModel.
 */
class GameViewModelFactory(private val database: AppDatabase, private val dbSettingsLabels: DBSettingsLabels) : ViewModelProvider.Factory {
    /**
     * Creates a new instance of the given ViewModel.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(database, dbSettingsLabels) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}