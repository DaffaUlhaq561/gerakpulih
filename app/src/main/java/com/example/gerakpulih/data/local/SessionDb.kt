package com.example.gerakpulih.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gerakpulih.domain.model.ExerciseSession
import com.example.gerakpulih.domain.model.Side
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val startedAt: Long,
    val durationSec: Int,
    val totalReps: Int,
    val maxAngle: Float,
    val side: String,      // "LEFT" | "RIGHT"
    val painScore: Int?,
)

fun SessionEntity.toDomain() = ExerciseSession(
    id = id,
    exerciseId = exerciseId,
    startedAt = startedAt,
    durationSec = durationSec,
    totalReps = totalReps,
    maxAngle = maxAngle,
    side = Side.valueOf(side),
    painScore = painScore,
)

fun ExerciseSession.toEntity() = SessionEntity(
    id = id,
    exerciseId = exerciseId,
    startedAt = startedAt,
    durationSec = durationSec,
    totalReps = totalReps,
    maxAngle = maxAngle,
    side = side.name,
    painScore = painScore,
)

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: Long): SessionEntity?

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("UPDATE sessions SET painScore = :painScore WHERE id = :id")
    suspend fun updatePainScore(id: Long, painScore: Int)
}

@Database(entities = [SessionEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "gerakpulih.db").build()
    }
}
