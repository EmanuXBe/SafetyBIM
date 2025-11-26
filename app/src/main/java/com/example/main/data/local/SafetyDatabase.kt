package com.example.main.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        RiskZoneEntity::class,
        HazardTypeEntity::class,
        RiskZoneHazardCrossRef::class,
        EvidenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(SafetyTypeConverters::class)
abstract class SafetyDatabase : RoomDatabase() {
    abstract fun riskZoneDao(): RiskZoneDao
    abstract fun hazardTypeDao(): HazardTypeDao

    companion object {
        @Volatile
        private var INSTANCE: SafetyDatabase? = null

        fun getInstance(context: Context): SafetyDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                SafetyDatabase::class.java,
                "safety-db"
            ).build().also { INSTANCE = it }
        }
    }
}
