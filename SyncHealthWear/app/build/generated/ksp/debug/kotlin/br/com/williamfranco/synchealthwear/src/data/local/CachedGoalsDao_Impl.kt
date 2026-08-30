package br.com.williamfranco.synchealthwear.src.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class CachedGoalsDao_Impl(
  __db: RoomDatabase,
) : CachedGoalsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCachedGoalsEntity: EntityInsertAdapter<CachedGoalsEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCachedGoalsEntity = object : EntityInsertAdapter<CachedGoalsEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `cached_goals` (`id`,`stepsTarget`,`hydrationTargetMl`,`heartRateMinBpm`,`heartRateMaxBpm`,`heartRateRecordIntervalMinutes`,`hydrationReminderIntervalMinutes`,`sleepTargetMinutes`,`workoutWeeklySessions`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CachedGoalsEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.stepsTarget.toLong())
        statement.bindLong(3, entity.hydrationTargetMl.toLong())
        statement.bindLong(4, entity.heartRateMinBpm.toLong())
        statement.bindLong(5, entity.heartRateMaxBpm.toLong())
        statement.bindLong(6, entity.heartRateRecordIntervalMinutes.toLong())
        statement.bindLong(7, entity.hydrationReminderIntervalMinutes.toLong())
        statement.bindLong(8, entity.sleepTargetMinutes.toLong())
        statement.bindLong(9, entity.workoutWeeklySessions.toLong())
        statement.bindLong(10, entity.updatedAt)
      }
    }
  }

  public override suspend fun upsert(entity: CachedGoalsEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfCachedGoalsEntity.insert(_connection, entity)
  }

  public override suspend fun `get`(): CachedGoalsEntity? {
    val _sql: String = "SELECT * FROM cached_goals WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStepsTarget: Int = getColumnIndexOrThrow(_stmt, "stepsTarget")
        val _columnIndexOfHydrationTargetMl: Int = getColumnIndexOrThrow(_stmt, "hydrationTargetMl")
        val _columnIndexOfHeartRateMinBpm: Int = getColumnIndexOrThrow(_stmt, "heartRateMinBpm")
        val _columnIndexOfHeartRateMaxBpm: Int = getColumnIndexOrThrow(_stmt, "heartRateMaxBpm")
        val _columnIndexOfHeartRateRecordIntervalMinutes: Int = getColumnIndexOrThrow(_stmt,
            "heartRateRecordIntervalMinutes")
        val _columnIndexOfHydrationReminderIntervalMinutes: Int = getColumnIndexOrThrow(_stmt,
            "hydrationReminderIntervalMinutes")
        val _columnIndexOfSleepTargetMinutes: Int = getColumnIndexOrThrow(_stmt,
            "sleepTargetMinutes")
        val _columnIndexOfWorkoutWeeklySessions: Int = getColumnIndexOrThrow(_stmt,
            "workoutWeeklySessions")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: CachedGoalsEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpStepsTarget: Int
          _tmpStepsTarget = _stmt.getLong(_columnIndexOfStepsTarget).toInt()
          val _tmpHydrationTargetMl: Int
          _tmpHydrationTargetMl = _stmt.getLong(_columnIndexOfHydrationTargetMl).toInt()
          val _tmpHeartRateMinBpm: Int
          _tmpHeartRateMinBpm = _stmt.getLong(_columnIndexOfHeartRateMinBpm).toInt()
          val _tmpHeartRateMaxBpm: Int
          _tmpHeartRateMaxBpm = _stmt.getLong(_columnIndexOfHeartRateMaxBpm).toInt()
          val _tmpHeartRateRecordIntervalMinutes: Int
          _tmpHeartRateRecordIntervalMinutes =
              _stmt.getLong(_columnIndexOfHeartRateRecordIntervalMinutes).toInt()
          val _tmpHydrationReminderIntervalMinutes: Int
          _tmpHydrationReminderIntervalMinutes =
              _stmt.getLong(_columnIndexOfHydrationReminderIntervalMinutes).toInt()
          val _tmpSleepTargetMinutes: Int
          _tmpSleepTargetMinutes = _stmt.getLong(_columnIndexOfSleepTargetMinutes).toInt()
          val _tmpWorkoutWeeklySessions: Int
          _tmpWorkoutWeeklySessions = _stmt.getLong(_columnIndexOfWorkoutWeeklySessions).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              CachedGoalsEntity(_tmpId,_tmpStepsTarget,_tmpHydrationTargetMl,_tmpHeartRateMinBpm,_tmpHeartRateMaxBpm,_tmpHeartRateRecordIntervalMinutes,_tmpHydrationReminderIntervalMinutes,_tmpSleepTargetMinutes,_tmpWorkoutWeeklySessions,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
