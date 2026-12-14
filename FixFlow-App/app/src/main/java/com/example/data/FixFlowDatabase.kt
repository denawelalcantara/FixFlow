package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        ServiceEntity::class,
        ServiceRequestEntity::class,
        NotificationEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
@TypeConverters(FixFlowConverters::class)
abstract class FixFlowDatabase : RoomDatabase() {
    abstract fun fixFlowDao(): FixFlowDao

    companion object {
        @Volatile
        private var instance: FixFlowDatabase? = null

        fun getInstance(context: Context): FixFlowDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FixFlowDatabase::class.java,
                    "fixflow_database.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
