package com.example.core

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val LEVELS = "levels"
    const val GAME = "game/{levelId}/{continueSaved}/{customGroup}/{customTier}"
    const val VICTORY = "victory"
    const val ANIMALS = "animals"
    const val STICKERS = "stickers"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val PARENT = "parent"

    fun gameRoute(
        levelId: Int,
        continueSaved: Boolean = false,
        customGroup: String = "NONE",
        customTier: String = "EASY"
    ): String = "game/$levelId/$continueSaved/$customGroup/$customTier"
}
