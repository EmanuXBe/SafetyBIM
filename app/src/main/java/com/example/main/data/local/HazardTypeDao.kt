package com.example.main.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HazardTypeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(types: List<HazardTypeEntity>)

    @Query("SELECT * FROM hazard_types ORDER BY label")
    fun observeTypes(): Flow<List<HazardTypeEntity>>

    @Query("SELECT COUNT(*) FROM hazard_types")
    suspend fun count(): Int
}
