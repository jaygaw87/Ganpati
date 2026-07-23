package com.example.data

import kotlinx.coroutines.flow.Flow

class DevotionalRepository(private val dao: DevotionalDao) {
    val allFavorites: Flow<List<FavoriteItem>> = dao.getAllFavorites()
    val allJapRecords: Flow<List<JapRecord>> = dao.getAllJapRecords()
    val allMantras: Flow<List<MantraEntity>> = dao.getAllMantras()

    suspend fun insertFavorite(item: FavoriteItem) {
        dao.insertFavorite(item)
    }

    suspend fun deleteFavorite(item: FavoriteItem) {
        dao.deleteFavorite(item)
    }

    fun isFavorite(id: String): Flow<Boolean> {
        return dao.isFavorite(id)
    }

    suspend fun insertJapRecord(record: JapRecord) {
        dao.insertJapRecord(record)
    }

    suspend fun clearJapHistory() {
        dao.clearJapHistory()
    }

    suspend fun insertMantra(mantra: MantraEntity) {
        dao.insertMantra(mantra)
    }

    suspend fun updateMantra(mantra: MantraEntity) {
        dao.updateMantra(mantra)
    }

    suspend fun deleteMantra(mantra: MantraEntity) {
        dao.deleteMantra(mantra)
    }

    suspend fun getMantraById(id: Int): MantraEntity? {
        return dao.getMantraById(id)
    }
}
