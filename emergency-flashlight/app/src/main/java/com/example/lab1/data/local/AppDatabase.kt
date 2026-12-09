package com.example.lab1.data.local

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SensorRecord::class, ActuatorEvent::class],
    version = 3,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensorDao(): SensorDao
    abstract fun actuatorEventDao(): ActuatorEventDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /** One database per process; the single repository in [com.example.lab1.FlashlightApp] owns it. */
        fun getInstance(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "flashlight.db")
                .addMigrations(object : androidx.room.migration.Migration(1, 2) {
                    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("ALTER TABLE sensor_records ADD COLUMN eventId TEXT NOT NULL DEFAULT ''")
                        db.execSQL("UPDATE sensor_records SET eventId = 'legacy-' || id")
                        db.execSQL("ALTER TABLE sensor_records ADD COLUMN activity TEXT")
                        db.execSQL("ALTER TABLE sensor_records ADD COLUMN confidence REAL")
                    }
                })
                .addMigrations(object : androidx.room.migration.Migration(2,3) {
                    override fun migrate(db:androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("ALTER TABLE sensor_records ADD COLUMN ruleStatus TEXT NOT NULL DEFAULT 'NORMAL'")
                        db.execSQL("ALTER TABLE sensor_records ADD COLUMN thresholdG REAL NOT NULL DEFAULT 2.5")
                    }
                })
                .build()
                .also { instance = it }
        }
    }
}
