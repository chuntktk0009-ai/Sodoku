package com.example.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LevelRecordEntity::class, ActiveGameEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ChiBiDatabase : RoomDatabase() {
    abstract fun chiBiDao(): ChiBiDao

    companion object {
        @Volatile
        private var INSTANCE: ChiBiDatabase? = null

        fun getInstance(context: Context): ChiBiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChiBiDatabase::class.java,
                    "chibi_sudoku.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
