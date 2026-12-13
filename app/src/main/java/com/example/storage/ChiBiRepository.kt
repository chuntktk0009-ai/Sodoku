package com.example.storage

import com.example.animals.ChibiCatalog
import com.example.progress.AgeGroup
import com.example.progress.ProgressCatalog
import com.example.progress.SupportMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class UserProgressSnapshot(
    val settings: UserSettings = UserSettings(),
    val recordsByLevel: Map<Int, LevelRecordEntity> = emptyMap(),
    val activeGame: ActiveGameEntity? = null
) {
    val totalStars: Int
        get() = recordsByLevel.values.sumOf { it.stars }

    val completedLevelsCount: Int
        get() = recordsByLevel.values.count { it.stars > 0 }

    val maxUnlockedLevelId: Int
        get() {
            val highestCompleted = recordsByLevel.values
                .filter { it.stars > 0 }
                .maxOfOrNull { it.levelId } ?: 0
            return (highestCompleted + 1).coerceAtLeast(1)
        }

    fun isLevelUnlocked(levelId: Int): Boolean {
        if (levelId == 1) return true
        if ((recordsByLevel[levelId]?.stars ?: 0) > 0) return true
        val spec = ProgressCatalog.levelById(levelId) ?: return true
        if (spec.levelNumberInGroup == 1) return true
        return (recordsByLevel[levelId - 1]?.stars ?: 0) > 0
    }

    val unlockedCharacterIds: Set<Int>
        get() = ChibiCatalog.allCharacters
            .filter { totalStars >= it.unlockStarsRequired }
            .map { it.id }
            .toSet()

    val unlockedStickerIds: Set<String>
        get() = buildSet {
            if (completedLevelsCount >= 1) add("stk_first_win")
            if (recordsByLevel.values.any { it.stars >= 3 }) add("stk_3_stars")
            val c1Done = recordsByLevel.keys.count {
                ProgressCatalog.levelById(it)?.ageGroup == AgeGroup.BEGINNER && (recordsByLevel[it]?.stars ?: 0) > 0
            }
            if (c1Done >= 5) add("stk_c1_done")
            if (recordsByLevel.keys.any {
                ProgressCatalog.levelById(it)?.ageGroup == AgeGroup.EXPLORER && (recordsByLevel[it]?.stars ?: 0) > 0
            }) add("stk_explorer")
            if (settings.numberModeWins >= 1) add("stk_number_wiz")
            if (settings.noHintWins >= 1) add("stk_no_hint")
            if (recordsByLevel.keys.any {
                ProgressCatalog.levelById(it)?.ageGroup == AgeGroup.SMART && (recordsByLevel[it]?.stars ?: 0) > 0
            }) add("stk_smart_6x6")
            if (totalStars >= 20) add("stk_20_stars")
            if (recordsByLevel.keys.any {
                ProgressCatalog.levelById(it)?.ageGroup == AgeGroup.GENIUS && (recordsByLevel[it]?.stars ?: 0) > 0
            }) add("stk_genius_9x9")
            if (settings.endlessWins >= 1) add("stk_endless")
            if (totalStars >= 40) add("stk_40_stars")
            if (totalStars >= 60) add("stk_master_all")
        }

    val nextSuggestedLevelId: Int
        get() = activeGame?.levelId
            ?: ProgressCatalog.curatedLevels
                .firstOrNull { (recordsByLevel[it.id]?.stars ?: 0) == 0 && isLevelUnlocked(it.id) }
                ?.id
            ?: 1

    fun badgeProgress(badgeId: String): Int = when (badgeId) {
        "bdg_levels_5", "bdg_levels_15" -> completedLevelsCount
        "bdg_stars_30" -> totalStars
        "bdg_no_hint_5" -> settings.noHintWins
        "bdg_num_mode_3" -> settings.numberModeWins
        "bdg_endless_3" -> settings.endlessWins
        else -> 0
    }
}

class ChiBiRepository(
    private val dao: ChiBiDao,
    private val prefs: PreferencesRepository
) {
    val snapshotFlow: Flow<UserProgressSnapshot> = combine(
        prefs.settingsFlow,
        dao.observeLevelRecords(),
        dao.observeActiveGame()
    ) { settings, records, activeGame ->
        UserProgressSnapshot(
            settings = settings,
            recordsByLevel = records.associateBy { it.levelId },
            activeGame = activeGame
        )
    }

    suspend fun getActiveGame(): ActiveGameEntity? = dao.getActiveGame()

    suspend fun saveActiveGame(game: ActiveGameEntity) = dao.saveActiveGame(game)

    suspend fun clearActiveGame() = dao.clearActiveGame()

    suspend fun setNumberMode(isNumberMode: Boolean) = prefs.setNumberMode(isNumberMode)

    suspend fun setSoundEnabled(enabled: Boolean) = prefs.setSoundEnabled(enabled)

    suspend fun setEffectsEnabled(enabled: Boolean) = prefs.setEffectsEnabled(enabled)

    suspend fun setSupportMode(mode: SupportMode) = prefs.setSupportMode(mode)

    suspend fun setActiveCompanionId(id: Int) = prefs.setActiveCompanionId(id)

    suspend fun recordLevelCompletion(
        levelId: Int,
        starsEarned: Int,
        scoreEarned: Int,
        usedNumberMode: Boolean,
        usedNoHints: Boolean,
        isEndless: Boolean
    ) {
        if (!isEndless) {
            val existing = dao.getLevelRecord(levelId)
            val updated = LevelRecordEntity(
                levelId = levelId,
                stars = maxOf(existing?.stars ?: 0, starsEarned),
                bestScore = maxOf(existing?.bestScore ?: 0, scoreEarned),
                completedCount = (existing?.completedCount ?: 0) + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
            dao.upsertLevelRecord(updated)
        }
        prefs.recordWinStats(
            pointsEarned = scoreEarned,
            usedNumberMode = usedNumberMode,
            usedNoHints = usedNoHints,
            isEndless = isEndless
        )
        dao.clearActiveGame()
    }

    suspend fun unlockAllLevelsForTestingOrParent() {
        ProgressCatalog.curatedLevels.forEach { level ->
            val existing = dao.getLevelRecord(level.id)
            if (existing == null) {
                dao.upsertLevelRecord(
                    LevelRecordEntity(
                        levelId = level.id,
                        stars = 1,
                        bestScore = level.rewardPoints,
                        completedCount = 1,
                        lastPlayedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun resetAllProgress() {
        dao.clearAllLevelRecords()
        dao.clearActiveGame()
        prefs.resetAllStats()
    }
}

fun IntArray.toCsv(): String = joinToString(",")
fun BooleanArray.toCsv(): String = joinToString(",") { if (it) "1" else "0" }

fun String.toIntArrayCsv(): IntArray =
    if (isBlank()) IntArray(0) else split(",").map { it.trim().toIntOrNull() ?: 0 }.toIntArray()

fun String.toBooleanArrayCsv(): BooleanArray =
    if (isBlank()) BooleanArray(0) else split(",").map { it.trim() == "1" }.toBooleanArray()
