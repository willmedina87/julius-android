package com.willmedina.julius

import android.app.Application
import com.willmedina.julius.data.cloud.CloudSyncRepository
import com.willmedina.julius.data.local.AppPreferences
import com.willmedina.julius.data.local.JuliusDatabase
import com.willmedina.julius.data.repository.JuliusRepository

class JuliusApplication : Application() {
    val appPreferences: AppPreferences by lazy { AppPreferences(this) }
    val database: JuliusDatabase by lazy { JuliusDatabase.getInstance(this) }
    val cloudSync: CloudSyncRepository by lazy { CloudSyncRepository(this, database) }
    val repository: JuliusRepository by lazy { JuliusRepository(this, database, cloudSync) }
}
