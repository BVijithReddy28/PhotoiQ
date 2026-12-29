package com.photoiq.ai.data.local.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "photo_analysis_cache")
data class PhotoAnalysisEntity(
    @PrimaryKey val uriString: String,
    val sharpnessScore: Int,
    val blurScore: Int,
    val brightnessScore: Int,
    val exposureBalanceScore: Int,
    val contrastScore: Int,
    val noiseEstimateScore: Int,
    val colorBalanceScore: Int,
    val compositionScore: Int,
    val overallScore: Int,
    val summaryHints: String,
    val analyzedAtMs: Long
)

@Entity(tableName = "ai_guidance_history")
data class AiGuidanceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prompt: String,
    val sceneUnderstanding: String,
    val recommendedAngle: String,
    val compositionTip: String,
    val lightingTip: String,
    val source: String,
    val createdAtMs: Long
)

@Dao
interface PhotoAnalysisDao {
    @Query("SELECT * FROM photo_analysis_cache WHERE uriString = :uriString LIMIT 1")
    suspend fun getByUri(uriString: String): PhotoAnalysisEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PhotoAnalysisEntity)

    @Query("SELECT * FROM photo_analysis_cache ORDER BY analyzedAtMs DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<PhotoAnalysisEntity>>

    @Query("DELETE FROM photo_analysis_cache")
    suspend fun clearAll()
}

@Dao
interface AiGuidanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AiGuidanceHistoryEntity)

    @Query("SELECT * FROM ai_guidance_history ORDER BY createdAtMs DESC LIMIT 25")
    fun observeHistory(): Flow<List<AiGuidanceHistoryEntity>>

    @Query("DELETE FROM ai_guidance_history")
    suspend fun clearHistory()
}

@Database(
    entities = [PhotoAnalysisEntity::class, AiGuidanceHistoryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class PhotoIQDatabase : RoomDatabase() {
    abstract fun photoAnalysisDao(): PhotoAnalysisDao
    abstract fun aiGuidanceDao(): AiGuidanceDao
}
