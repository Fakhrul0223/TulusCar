package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [VehicleEntity::class, ServiceLogEntity::class],
    version = 2,
    exportSchema = false
)
abstract class TulusDatabase : RoomDatabase() {
    abstract fun tulusDao(): TulusDao

    companion object {
        @Volatile
        private var INSTANCE: TulusDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicles ADD COLUMN roadTaxExpiryIso TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE vehicles ADD COLUMN insuranceExpiryIso TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): TulusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TulusDatabase::class.java,
                    "tuluscar_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
