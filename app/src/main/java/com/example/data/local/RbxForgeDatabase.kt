package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_accounts")
data class SavedAccountEntity(
  @PrimaryKey val userId: Long,
  val username: String,
  val displayName: String,
  val avatarUrl: String,
  val lastRobux: Long,
  val isPremium: Boolean,
  val lastVerifiedAt: Long,
  val persistedEncrypted: Boolean,
)

@Entity(tableName = "automation_rules")
data class AutomationRuleEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
  val isEnabled: Boolean,
  val intervalSeconds: Int,
  val configText: String,
  val lastRunAt: Long,
  val runCount: Int,
  val lastStatus: String,
)

@Entity(tableName = "action_logs")
data class ActionLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val timestamp: Long,
  val level: String, // OK, INFO, WARN, ERR
  val category: String,
  val endpoint: String,
  val message: String,
)

@Entity(tableName = "bio_presets")
data class BioPresetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val label: String,
  val content: String,
  val createdAt: Long,
)

@Dao
interface SavedAccountDao {
  @Query("SELECT * FROM saved_accounts ORDER BY lastVerifiedAt DESC")
  fun observeAccounts(): Flow<List<SavedAccountEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(account: SavedAccountEntity)

  @Query("DELETE FROM saved_accounts WHERE userId = :userId")
  suspend fun deleteById(userId: Long)

  @Query("DELETE FROM saved_accounts")
  suspend fun clearAll()
}

@Dao
interface AutomationRuleDao {
  @Query("SELECT * FROM automation_rules ORDER BY id ASC")
  fun observeRules(): Flow<List<AutomationRuleEntity>>

  @Query("SELECT * FROM automation_rules")
  suspend fun getAll(): List<AutomationRuleEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(rule: AutomationRuleEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertDefaults(rules: List<AutomationRuleEntity>)

  @Query("UPDATE automation_rules SET isEnabled = 0")
  suspend fun disableAll()
}

@Dao
interface ActionLogDao {
  @Query("SELECT * FROM action_logs ORDER BY id DESC LIMIT 120")
  fun observeRecent(): Flow<List<ActionLogEntity>>

  @Insert
  suspend fun insert(log: ActionLogEntity)

  @Query("DELETE FROM action_logs")
  suspend fun clearAll()
}

@Dao
interface BioPresetDao {
  @Query("SELECT * FROM bio_presets ORDER BY id DESC")
  fun observePresets(): Flow<List<BioPresetEntity>>

  @Query("SELECT * FROM bio_presets ORDER BY id ASC")
  suspend fun getAll(): List<BioPresetEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(preset: BioPresetEntity)

  @Query("DELETE FROM bio_presets WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM bio_presets")
  suspend fun clearAll()
}

@Database(
  entities = [
    SavedAccountEntity::class,
    AutomationRuleEntity::class,
    ActionLogEntity::class,
    BioPresetEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class RbxForgeDatabase : RoomDatabase() {
  abstract fun savedAccountDao(): SavedAccountDao
  abstract fun automationRuleDao(): AutomationRuleDao
  abstract fun actionLogDao(): ActionLogDao
  abstract fun bioPresetDao(): BioPresetDao

  companion object {
    @Volatile
    private var INSTANCE: RbxForgeDatabase? = null

    fun getInstance(context: Context): RbxForgeDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          RbxForgeDatabase::class.java,
          "rbxforge_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
