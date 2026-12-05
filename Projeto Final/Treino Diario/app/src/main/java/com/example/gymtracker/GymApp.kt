package com.example.gymtracker

import android.app.Application
import com.example.gymtracker.data.AppDatabase
import com.example.gymtracker.data.GymRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GymApp : Application() {
    lateinit var repository: GymRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = GymRepository(AppDatabase.get(this))
        CoroutineScope(Dispatchers.IO).launch { repository.seedIfEmpty() }
    }
}
