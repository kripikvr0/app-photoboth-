package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "creations")
data class CreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imagePath: String,
    val type: String, // "STRIP" or "COLLAGE"
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface CreationDao {
    @Query("SELECT * FROM creations ORDER BY timestamp DESC")
    fun getAllCreations(): Flow<List<CreationEntity>>

    @Insert
    suspend fun insertCreation(creation: CreationEntity)

    @Delete
    suspend fun deleteCreation(creation: CreationEntity)
}

@Database(entities = [CreationEntity::class], version = 1, exportSchema = false)
abstract class GalleryDatabase : RoomDatabase() {
    abstract fun creationDao(): CreationDao
}
