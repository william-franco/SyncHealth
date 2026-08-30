package br.com.williamfranco.synchealthwear.src.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TodayStepsEntity::class,
        TodayHydrationEntity::class,
        TodayHeartRateEntity::class,
        CachedGoalsEntity::class,
        TodaySleepEntity::class,
        PendingEventEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class WearDatabase : RoomDatabase() {
    abstract fun todayStepsDao(): TodayStepsDao
    abstract fun todayHydrationDao(): TodayHydrationDao
    abstract fun todayHeartRateDao(): TodayHeartRateDao
    abstract fun cachedGoalsDao(): CachedGoalsDao
    abstract fun todaySleepDao(): TodaySleepDao
    abstract fun pendingEventDao(): PendingEventDao

    companion object {
        fun build(context: Context): WearDatabase =
            Room.databaseBuilder(context, WearDatabase::class.java, "synchealth_wear.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
