package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logo: String,
    val streamUrl: String,
    val category: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_watched")
data class RecentWatchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logo: String,
    val streamUrl: String,
    val category: String,
    val lastWatched: Long = System.currentTimeMillis()
)

@Dao
interface IPTVDao {
    // Favorites
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: String)

    @Query("SELECT EXISTS(SELECT * FROM favorites WHERE id = :id)")
    fun isFavorite(id: String): Flow<Boolean>

    // Recently Watched
    @Query("SELECT * FROM recently_watched ORDER BY lastWatched DESC LIMIT 15")
    fun getRecentWatchHistory(): Flow<List<RecentWatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentWatch(recent: RecentWatchEntity)

    @Query("DELETE FROM recently_watched WHERE id = :id")
    suspend fun deleteRecentWatchById(id: String)

    @Query("DELETE FROM recently_watched")
    suspend fun clearHistory()
}

@Database(entities = [FavoriteEntity::class, RecentWatchEntity::class], version = 1, exportSchema = false)
abstract class IPTVDatabase : RoomDatabase() {
    abstract fun iptvDao(): IPTVDao

    companion object {
        @Volatile
        private var INSTANCE: IPTVDatabase? = null

        fun getDatabase(context: Context): IPTVDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    IPTVDatabase::class.java,
                    "iptv_ultimate_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
