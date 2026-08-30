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
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TodayHydrationDao_Impl(
  __db: RoomDatabase,
) : TodayHydrationDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTodayHydrationEntity: EntityInsertAdapter<TodayHydrationEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTodayHydrationEntity = object :
        EntityInsertAdapter<TodayHydrationEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `today_hydration` (`id`,`date`,`amountMl`,`timestamp`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TodayHydrationEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.date)
        statement.bindLong(3, entity.amountMl.toLong())
        statement.bindLong(4, entity.timestamp)
      }
    }
  }

  public override suspend fun insert(entity: TodayHydrationEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfTodayHydrationEntity.insert(_connection, entity)
  }

  public override suspend fun totalForDate(date: String): Int {
    val _sql: String = "SELECT COALESCE(SUM(amountMl), 0) FROM today_hydration WHERE date = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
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

  public override suspend fun entriesForDate(date: String): List<TodayHydrationEntity> {
    val _sql: String = "SELECT * FROM today_hydration WHERE date = ? ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfAmountMl: Int = getColumnIndexOrThrow(_stmt, "amountMl")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<TodayHydrationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TodayHydrationEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpAmountMl: Int
          _tmpAmountMl = _stmt.getLong(_columnIndexOfAmountMl).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item = TodayHydrationEntity(_tmpId,_tmpDate,_tmpAmountMl,_tmpTimestamp)
          _result.add(_item)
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
