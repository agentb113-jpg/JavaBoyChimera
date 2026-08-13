package com.example.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "high_scores")
data class HighScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: String,
    val gameTitle: String,
    val score: Int,
    val playerName: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "save_states")
data class SaveStateEntity(
    @PrimaryKey val slotId: String, // e.g. "pixel_quest_slot_1"
    val gameId: String,
    val gameTitle: String,
    val timestamp: Long = System.currentTimeMillis(),
    val stateDataJson: String,
    val score: Int = 0,
    val level: Int = 1
)

@Entity(tableName = "key_bindings")
data class KeyBindingEntity(
    @PrimaryKey val bbKeyChar: String, // e.g. "W", "A", "S", "D", "Z", "X"
    val gbcAction: String // e.g. "UP", "DOWN", "LEFT", "RIGHT", "A", "B", "START", "SELECT", "TURBO"
)

@Entity(tableName = "custom_roms")
data class CustomRomEntity(
    @PrimaryKey val romId: String,
    val title: String,
    val filename: String,
    val romHexData: String,
    val addedDate: Long = System.currentTimeMillis()
)

@Dao
interface HighScoreDao {
    @Query("SELECT * FROM high_scores WHERE gameId = :gameId ORDER BY score DESC LIMIT 10")
    fun getTopScoresForGame(gameId: String): Flow<List<HighScoreEntity>>

    @Query("SELECT * FROM high_scores ORDER BY score DESC LIMIT 20")
    fun getAllHighScores(): Flow<List<HighScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighScore(highScore: HighScoreEntity)
}

@Dao
interface SaveStateDao {
    @Query("SELECT * FROM save_states WHERE gameId = :gameId ORDER BY timestamp DESC")
    fun getSaveStatesForGame(gameId: String): Flow<List<SaveStateEntity>>

    @Query("SELECT * FROM save_states WHERE slotId = :slotId")
    suspend fun getSaveStateById(slotId: String): SaveStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaveState(saveState: SaveStateEntity)

    @Query("DELETE FROM save_states WHERE slotId = :slotId")
    suspend fun deleteSaveState(slotId: String)
}

@Dao
interface KeyBindingDao {
    @Query("SELECT * FROM key_bindings")
    fun getAllKeyBindings(): Flow<List<KeyBindingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKeyBinding(keyBinding: KeyBindingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bindings: List<KeyBindingEntity>)
}

@Dao
interface CustomRomDao {
    @Query("SELECT * FROM custom_roms ORDER BY addedDate DESC")
    fun getAllCustomRoms(): Flow<List<CustomRomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomRom(rom: CustomRomEntity)

    @Query("DELETE FROM custom_roms WHERE romId = :romId")
    suspend fun deleteCustomRom(romId: String)
}

@Database(
    entities = [HighScoreEntity::class, SaveStateEntity::class, KeyBindingEntity::class, CustomRomEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun highScoreDao(): HighScoreDao
    abstract fun saveStateDao(): SaveStateDao
    abstract fun keyBindingDao(): KeyBindingDao
    abstract fun customRomDao(): CustomRomDao
}
