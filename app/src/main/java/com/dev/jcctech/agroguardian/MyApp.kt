package com.dev.jcctech.agroguardian

import android.app.Application
import android.util.Log
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dev.jcctech.agroguardian.data.db.AppDatabase
import com.dev.jcctech.agroguardian.data.inyection.LocalDatabase

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        LocalDatabase.instance = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "agroguardian.db"
        )
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .fallbackToDestructiveMigration(true)
            .build()

        Log.d("MyApp", "Base de datos inicializada.")
    }
}
