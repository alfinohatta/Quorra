package com.example.quorra.data.local

import android.content.Context
import androidx.room.*
import com.example.quorra.data.model.*

@Database(
    entities = [
        Company::class,
        User::class,
        Recommendation::class, 
        Playbook::class, 
        DataSource::class, 
        Outcome::class, 
        WhatIfScenario::class, 
        ScenarioOption::class, 
        DecisionAuditLog::class,
        EscalationRule::class,
        Decision::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class QuorraDatabase : RoomDatabase() {
    abstract fun quorraDao(): QuorraDao

    companion object {
        @Volatile
        private var INSTANCE: QuorraDatabase? = null

        fun getDatabase(context: Context): QuorraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QuorraDatabase::class.java,
                    "quorra_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
