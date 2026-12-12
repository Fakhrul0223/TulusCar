package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [VehicleEntity::class, ServiceLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TulusDatabase : RoomDatabase() {
    abstract fun tulusDao(): TulusDao

    companion object {
        @Volatile
        private var INSTANCE: TulusDatabase? = null

        fun getInstance(context: Context): TulusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TulusDatabase::class.java,
                    "tuluscar_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
