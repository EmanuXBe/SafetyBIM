package com.example.main

import android.app.Application
import com.example.main.data.RiskZoneRepository
import com.example.main.data.local.SafetyDatabase

class SafetyApp : Application() {
    val repository: RiskZoneRepository by lazy {
        val database = SafetyDatabase.getInstance(this)
        RiskZoneRepository(database.riskZoneDao(), database.hazardTypeDao())
    }
}
