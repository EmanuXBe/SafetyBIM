package com.example.main.data.local

import androidx.room.TypeConverter
import com.example.main.data.model.SyncState
import com.example.main.data.model.VerificationStatus
import java.util.UUID

class SafetyTypeConverters {
    @TypeConverter
    fun fromUuid(uuid: UUID?): String? = uuid?.toString()

    @TypeConverter
    fun toUuid(value: String?): UUID? = value?.let(UUID::fromString)

    @TypeConverter
    fun fromSyncState(state: SyncState?): String? = state?.name

    @TypeConverter
    fun toSyncState(value: String?): SyncState? = value?.let { SyncState.valueOf(it) }

    @TypeConverter
    fun fromVerificationStatus(status: VerificationStatus?): String? = status?.name

    @TypeConverter
    fun toVerificationStatus(value: String?): VerificationStatus? = value?.let { VerificationStatus.valueOf(it) }
}
