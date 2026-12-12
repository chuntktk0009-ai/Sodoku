package com.example.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_records")
data class LevelRecordEntity(
    @PrimaryKey val levelId: Int,
    val stars: Int,
    val bestScore: Int,
    val completedCount: Int,
    val lastPlayedAt: Long
)

@Entity(tableName = "active_game")
data class ActiveGameEntity(
    @PrimaryKey val id: Int = 1,
    val levelId: Int,
    val levelTitle: String,
    val gridSize: Int,
    val ageGroupCode: String,
    val difficultyName: String,
    val puzzleCsv: String,
    val boardCsv: String,
    val solutionCsv: String,
    val fixedCsv: String,
    val hintsUsed: Int,
    val mistakesCount: Int,
    val maxHintsAllowed: Int,
    val elapsedSeconds: Int,
    val selectedIndex: Int,
    val isEndlessGenerated: Boolean
)
