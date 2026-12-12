package com.example.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChiBiDao {
    @Query("SELECT * FROM level_records ORDER BY levelId ASC")
    fun observeLevelRecords(): Flow<List<LevelRecordEntity>>

    @Query("SELECT * FROM level_records WHERE levelId = :levelId LIMIT 1")
    suspend fun getLevelRecord(levelId: Int): LevelRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelRecord(record: LevelRecordEntity)

    @Query("DELETE FROM level_records")
    suspend fun clearAllLevelRecords()

    @Query("SELECT * FROM active_game WHERE id = 1 LIMIT 1")
    fun observeActiveGame(): Flow<ActiveGameEntity?>

    @Query("SELECT * FROM active_game WHERE id = 1 LIMIT 1")
    suspend fun getActiveGame(): ActiveGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveActiveGame(game: ActiveGameEntity)

    @Query("DELETE FROM active_game")
    suspend fun clearActiveGame()
}
