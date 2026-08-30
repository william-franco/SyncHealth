package br.com.williamfranco.synchealthapp.src.`data`.local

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
public class PendingSyncDao_Impl(
  __db: RoomDatabase,
) : PendingSyncDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPendingSyncEntity: EntityInsertAdapter<PendingSyncEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfPendingSyncEntity = object : EntityInsertAdapter<PendingSyncEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `pending_sync` (`id`,`eventJson`,`createdAt`,`retryCount`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PendingSyncEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.eventJson)
        statement.bindLong(3, entity.createdAt)
        statement.bindLong(4, entity.retryCount.toLong())
      }
    }
  }

  public override suspend fun insert(entity: PendingSyncEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfPendingSyncEntity.insert(_connection, entity)
  }

  public override suspend fun getAll(): List<PendingSyncEntity> {
    val _sql: String = "SELECT * FROM pending_sync ORDER BY createdAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEventJson: Int = getColumnIndexOrThrow(_stmt, "eventJson")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRetryCount: Int = getColumnIndexOrThrow(_stmt, "retryCount")
        val _result: MutableList<PendingSyncEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PendingSyncEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpEventJson: String
          _tmpEventJson = _stmt.getText(_columnIndexOfEventJson)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRetryCount: Int
          _tmpRetryCount = _stmt.getLong(_columnIndexOfRetryCount).toInt()
          _item = PendingSyncEntity(_tmpId,_tmpEventJson,_tmpCreatedAt,_tmpRetryCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(id: String) {
    val _sql: String = "DELETE FROM pending_sync WHERE id = ?"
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
