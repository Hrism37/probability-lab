package com.probabilitylab.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ExperimentRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LabDatabase : RoomDatabase() {
    abstract fun experimentDao(): ExperimentDao

    companion object {
        @Volatile
        private var instance: LabDatabase? = null

        fun get(context: Context): LabDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LabDatabase::class.java,
                    "probability_lab.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
