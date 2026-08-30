package br.com.williamfranco.synchealthapp.src.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StepEntryEntity::class,
        HydrationEntryEntity::class,
        HeartRateEntryEntity::class,
        DailyGoalsEntity::class,
        SleepSessionEntity::class,
        WorkoutSessionEntity::class,
        PendingSyncEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class SyncHealthDatabase : RoomDatabase() {
    abstract fun stepEntryDao(): StepEntryDao
    abstract fun hydrationEntryDao(): HydrationEntryDao
    abstract fun heartRateEntryDao(): HeartRateEntryDao
    abstract fun dailyGoalsDao(): DailyGoalsDao
    abstract fun sleepSessionDao(): SleepSessionDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun pendingSyncDao(): PendingSyncDao

    companion object {
        fun build(context: Context): SyncHealthDatabase =
            Room.databaseBuilder(context, SyncHealthDatabase::class.java, "synchealth.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
