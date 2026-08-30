package br.com.williamfranco.synchealthapp.src.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class WorkoutSessionDao_Impl(
  __db: RoomDatabase,
) : WorkoutSessionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWorkoutSessionEntity: EntityInsertAdapter<WorkoutSessionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWorkoutSessionEntity = object :
        EntityInsertAdapter<WorkoutSessionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `workout_sessions` (`id`,`type`,`startTime`,`endTime`,`durationMinutes`,`distanceMeters`,`avgHeartRateBpm`,`calories`,`gpsSource`,`timestamp`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSessionEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.type)
        statement.bindLong(3, entity.startTime)
        val _tmpEndTime: Long? = entity.endTime
        if (_tmpEndTime == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpEndTime)
        }
        statement.bindLong(5, entity.durationMinutes.toLong())
        val _tmpDistanceMeters: Int? = entity.distanceMeters
        if (_tmpDistanceMeters == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpDistanceMeters.toLong())
        }
        val _tmpAvgHeartRateBpm: Int? = entity.avgHeartRateBpm
        if (_tmpAvgHeartRateBpm == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpAvgHeartRateBpm.toLong())
        }
        val _tmpCalories: Int? = entity.calories
        if (_tmpCalories == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpCalories.toLong())
        }
        statement.bindText(9, entity.gpsSource)
        statement.bindLong(10, entity.timestamp)
        val _tmp: Int = if (entity.synced) 1 else 0
        statement.bindLong(11, _tmp.toLong())
      }
    }
  }

  public override suspend fun insert(entry: WorkoutSessionEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfWorkoutSessionEntity.insert(_connection, entry)
  }

  public override suspend fun getAll(): List<WorkoutSessionEntity> {
    val _sql: String = "SELECT * FROM workout_sessions ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfStartTime: Int = getColumnIndexOrThrow(_stmt, "startTime")
        val _columnIndexOfEndTime: Int = getColumnIndexOrThrow(_stmt, "endTime")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfDistanceMeters: Int = getColumnIndexOrThrow(_stmt, "distanceMeters")
        val _columnIndexOfAvgHeartRateBpm: Int = getColumnIndexOrThrow(_stmt, "avgHeartRateBpm")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfGpsSource: Int = getColumnIndexOrThrow(_stmt, "gpsSource")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfSynced: Int = getColumnIndexOrThrow(_stmt, "synced")
        val _result: MutableList<WorkoutSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSessionEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpStartTime: Long
          _tmpStartTime = _stmt.getLong(_columnIndexOfStartTime)
          val _tmpEndTime: Long?
          if (_stmt.isNull(_columnIndexOfEndTime)) {
            _tmpEndTime = null
          } else {
            _tmpEndTime = _stmt.getLong(_columnIndexOfEndTime)
          }
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpDistanceMeters: Int?
          if (_stmt.isNull(_columnIndexOfDistanceMeters)) {
            _tmpDistanceMeters = null
          } else {
            _tmpDistanceMeters = _stmt.getLong(_columnIndexOfDistanceMeters).toInt()
          }
          val _tmpAvgHeartRateBpm: Int?
          if (_stmt.isNull(_columnIndexOfAvgHeartRateBpm)) {
            _tmpAvgHeartRateBpm = null
          } else {
            _tmpAvgHeartRateBpm = _stmt.getLong(_columnIndexOfAvgHeartRateBpm).toInt()
          }
          val _tmpCalories: Int?
          if (_stmt.isNull(_columnIndexOfCalories)) {
            _tmpCalories = null
          } else {
            _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          }
          val _tmpGpsSource: String
          _tmpGpsSource = _stmt.getText(_columnIndexOfGpsSource)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSynced).toInt()
          _tmpSynced = _tmp != 0
          _item =
              WorkoutSessionEntity(_tmpId,_tmpType,_tmpStartTime,_tmpEndTime,_tmpDurationMinutes,_tmpDistanceMeters,_tmpAvgHeartRateBpm,_tmpCalories,_tmpGpsSource,_tmpTimestamp,_tmpSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countBetween(start: Long, end: Long): Int {
    val _sql: String =
        "SELECT COUNT(*) FROM workout_sessions WHERE timestamp >= ? AND timestamp < ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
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
