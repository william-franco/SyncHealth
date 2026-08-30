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
public class TodayStepsDao_Impl(
  __db: RoomDatabase,
) : TodayStepsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTodayStepsEntity: EntityInsertAdapter<TodayStepsEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTodayStepsEntity = object : EntityInsertAdapter<TodayStepsEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `today_steps` (`date`,`totalSteps`,`goal`,`updatedAt`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TodayStepsEntity) {
        statement.bindText(1, entity.date)
        statement.bindLong(2, entity.totalSteps.toLong())
        statement.bindLong(3, entity.goal.toLong())
        statement.bindLong(4, entity.updatedAt)
      }
    }
  }

  public override suspend fun upsert(entity: TodayStepsEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfTodayStepsEntity.insert(_connection, entity)
  }

  public override suspend fun `get`(date: String): TodayStepsEntity? {
    val _sql: String = "SELECT * FROM today_steps WHERE date = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfTotalSteps: Int = getColumnIndexOrThrow(_stmt, "totalSteps")
        val _columnIndexOfGoal: Int = getColumnIndexOrThrow(_stmt, "goal")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: TodayStepsEntity?
        if (_stmt.step()) {
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpTotalSteps: Int
          _tmpTotalSteps = _stmt.getLong(_columnIndexOfTotalSteps).toInt()
          val _tmpGoal: Int
          _tmpGoal = _stmt.getLong(_columnIndexOfGoal).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = TodayStepsEntity(_tmpDate,_tmpTotalSteps,_tmpGoal,_tmpUpdatedAt)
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
