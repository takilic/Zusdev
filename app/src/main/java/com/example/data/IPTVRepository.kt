package com.example.data

import kotlinx.coroutines.flow.Flow

class IPTVRepository(private val iptvDao: IPTVDao) {
    val allFavorites: Flow<List<FavoriteEntity>> = iptvDao.getAllFavorites()
    val recentWatchHistory: Flow<List<RecentWatchEntity>> = iptvDao.getRecentWatchHistory()

    suspend fun addFavorite(favorite: FavoriteEntity) {
        iptvDao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(favorite: FavoriteEntity) {
        iptvDao.deleteFavorite(favorite)
    }

    suspend fun removeFavoriteById(id: String) {
        iptvDao.deleteFavoriteById(id)
    }

    fun isFavorite(id: String): Flow<Boolean> {
        return iptvDao.isFavorite(id)
    }

    suspend fun addRecentWatch(recent: RecentWatchEntity) {
        iptvDao.insertRecentWatch(recent)
    }

    suspend fun removeRecentWatchById(id: String) {
        iptvDao.deleteRecentWatchById(id)
    }

    suspend fun clearHistory() {
        iptvDao.clearHistory()
    }
}
