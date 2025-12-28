package com.mymood.data.repo

import com.mymood.data.local.MoodDao
import com.mymood.data.local.MoodEntryEntity
import kotlinx.coroutines.flow.Flow

class MoodRepository(
    private val dao: MoodDao
) {
    fun observeAll(): Flow<List<MoodEntryEntity>> = dao.observeAll()

    suspend fun getById(id: Long): MoodEntryEntity? = dao.getById(id)

    suspend fun add(mood: String, note: String, epochDay: Long): Long {
        val entry = MoodEntryEntity(
            mood = mood,
            note = note,
            epochDay = epochDay
        )
        return dao.insert(entry)
    }

    suspend fun update(id: Long, mood: String, note: String, epochDay: Long) {
        val current = dao.getById(id) ?: return
        dao.update(
            current.copy(
                mood = mood,
                note = note,
                epochDay = epochDay,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(id: Long) {
        val current = dao.getById(id) ?: return
        dao.delete(current)
    }

    suspend fun deleteAll() = dao.deleteAll()
}
