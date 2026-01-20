package com.example.turnaplast_izmeno_vodija

import android.app.Application
import com.example.turnaplast_izmeno_vodija.data.AppDatabase

class MyApplication : Application() {
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }
}