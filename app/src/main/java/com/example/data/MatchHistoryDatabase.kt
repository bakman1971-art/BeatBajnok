package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val winnerName: String,
    val winnerScore: Int,
    val winnerCards: Int,
    val playerCount: Int,
    val originLabel: String,
    val roundCount: Int,
    val timestampMillis: Long = System.currentTimeMillis(),
    val standingsSummary: String
)

@Dao
interface MatchHistoryDao {
    @Query("SELECT * FROM match_history ORDER BY timestampMillis DESC LIMIT 50")
    fun observeHistory(): Flow<List<MatchHistoryEntity>>

    @Insert
    suspend fun insertMatch(entity: MatchHistoryEntity)

    @Query("DELETE FROM match_history")
    suspend fun clearAll()
}

@Database(entities = [MatchHistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchHistoryDao(): MatchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "utemido_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
