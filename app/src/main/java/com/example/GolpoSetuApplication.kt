package com.example

import android.app.Application
import com.example.data.local.GolpoSetuDatabase
import com.example.data.local.ReaderPreferences
import com.example.data.repository.GolpoSetuRepository

class GolpoSetuApplication : Application() {
    val database: GolpoSetuDatabase by lazy { GolpoSetuDatabase.getInstance(this) }
    val preferences: ReaderPreferences by lazy { ReaderPreferences(this) }
    val repository: GolpoSetuRepository by lazy { GolpoSetuRepository(database.dao(), preferences, this) }
}
