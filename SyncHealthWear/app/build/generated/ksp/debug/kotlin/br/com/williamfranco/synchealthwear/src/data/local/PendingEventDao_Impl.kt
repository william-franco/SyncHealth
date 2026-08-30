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
public class PendingEventDao_Impl(
  __db: RoomDatabase,
) : PendingEventDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPendingEventEntity: EntityInsertAdapter<PendingEventEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfPendingEventEntity = object : EntityInsertAdapter<PendingEventEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `pending_events` (`id`,`eventJson`,`createdAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PendingEventEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.eventJson)
        statement.bindLong(3, entity.createdAt)
      }
    }
  }

  public override suspend fun insert(entity: PendingEventEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfPendingEventEntity.insert(_connection, entity)
  }

  public override suspend fun getAll(): List<PendingEventEntity> {
    val _sql: String = "SELECT * FROM pending_events ORDER BY createdAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEventJson: Int = getColumnIndexOrThrow(_stmt, "eventJson")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<PendingEventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PendingEventEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpEventJson: String
          _tmpEventJson = _stmt.getText(_columnIndexOfEventJson)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = PendingEventEntity(_tmpId,_tmpEventJson,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(id: String) {
    val _sql: String = "DELETE FROM pending_events WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
