package br.com.williamfranco.synchealthapp.src.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SyncHealthDatabase_Impl : SyncHealthDatabase() {
  private val _stepEntryDao: Lazy<StepEntryDao> = lazy {
    StepEntryDao_Impl(this)
  }

  private val _hydrationEntryDao: Lazy<HydrationEntryDao> = lazy {
    HydrationEntryDao_Impl(this)
  }

  private val _heartRateEntryDao: Lazy<HeartRateEntryDao> = lazy {
    HeartRateEntryDao_Impl(this)
  }

  private val _dailyGoalsDao: Lazy<DailyGoalsDao> = lazy {
    DailyGoalsDao_Impl(this)
  }

  private val _sleepSessionDao: Lazy<SleepSessionDao> = lazy {
    SleepSessionDao_Impl(this)
  }

  private val _workoutSessionDao: Lazy<WorkoutSessionDao> = lazy {
    WorkoutSessionDao_Impl(this)
  }

  private val _pendingSyncDao: Lazy<PendingSyncDao> = lazy {
    PendingSyncDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2,
        "a9674e42b9c5b7f5430c74ffeff7acb8", "a0f7082e6abcb8ed39f4bd049fe3c0d7") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `step_entries` (`id` TEXT NOT NULL, `stepCount` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `hydration_entries` (`id` TEXT NOT NULL, `amountMl` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `heart_rate_entries` (`id` TEXT NOT NULL, `bpm` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `isAlert` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `daily_goals` (`id` INTEGER NOT NULL, `stepsTarget` INTEGER NOT NULL, `hydrationTargetMl` INTEGER NOT NULL, `heartRateMinBpm` INTEGER NOT NULL, `heartRateMaxBpm` INTEGER NOT NULL, `heartRateRecordIntervalMinutes` INTEGER NOT NULL, `hydrationReminderIntervalMinutes` INTEGER NOT NULL, `sleepTargetMinutes` INTEGER NOT NULL, `workoutWeeklySessions` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `sleep_sessions` (`id` TEXT NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER, `totalMinutes` INTEGER NOT NULL, `deepMinutes` INTEGER NOT NULL, `lightMinutes` INTEGER NOT NULL, `remMinutes` INTEGER NOT NULL, `source` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `workout_sessions` (`id` TEXT NOT NULL, `type` TEXT NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER, `durationMinutes` INTEGER NOT NULL, `distanceMeters` INTEGER, `avgHeartRateBpm` INTEGER, `calories` INTEGER, `gpsSource` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `pending_sync` (`id` TEXT NOT NULL, `eventJson` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `retryCount` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'a9674e42b9c5b7f5430c74ffeff7acb8')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `step_entries`")
        connection.execSQL("DROP TABLE IF EXISTS `hydration_entries`")
        connection.execSQL("DROP TABLE IF EXISTS `heart_rate_entries`")
        connection.execSQL("DROP TABLE IF EXISTS `daily_goals`")
        connection.execSQL("DROP TABLE IF EXISTS `sleep_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `workout_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `pending_sync`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsStepEntries: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStepEntries.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepEntries.put("stepCount", TableInfo.Column("stepCount", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepEntries.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepEntries.put("synced", TableInfo.Column("synced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStepEntries: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStepEntries: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoStepEntries: TableInfo = TableInfo("step_entries", _columnsStepEntries,
            _foreignKeysStepEntries, _indicesStepEntries)
        val _existingStepEntries: TableInfo = read(connection, "step_entries")
        if (!_infoStepEntries.equals(_existingStepEntries)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |step_entries(br.com.williamfranco.synchealthapp.src.data.local.StepEntryEntity).
              | Expected:
              |""".trimMargin() + _infoStepEntries + """
              |
              | Found:
              |""".trimMargin() + _existingStepEntries)
        }
        val _columnsHydrationEntries: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHydrationEntries.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHydrationEntries.put("amountMl", TableInfo.Column("amountMl", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHydrationEntries.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHydrationEntries.put("synced", TableInfo.Column("synced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHydrationEntries: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHydrationEntries: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHydrationEntries: TableInfo = TableInfo("hydration_entries",
            _columnsHydrationEntries, _foreignKeysHydrationEntries, _indicesHydrationEntries)
        val _existingHydrationEntries: TableInfo = read(connection, "hydration_entries")
        if (!_infoHydrationEntries.equals(_existingHydrationEntries)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |hydration_entries(br.com.williamfranco.synchealthapp.src.data.local.HydrationEntryEntity).
              | Expected:
              |""".trimMargin() + _infoHydrationEntries + """
              |
              | Found:
              |""".trimMargin() + _existingHydrationEntries)
        }
        val _columnsHeartRateEntries: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHeartRateEntries.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHeartRateEntries.put("bpm", TableInfo.Column("bpm", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsHeartRateEntries.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHeartRateEntries.put("isAlert", TableInfo.Column("isAlert", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHeartRateEntries.put("synced", TableInfo.Column("synced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHeartRateEntries: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHeartRateEntries: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHeartRateEntries: TableInfo = TableInfo("heart_rate_entries",
            _columnsHeartRateEntries, _foreignKeysHeartRateEntries, _indicesHeartRateEntries)
        val _existingHeartRateEntries: TableInfo = read(connection, "heart_rate_entries")
        if (!_infoHeartRateEntries.equals(_existingHeartRateEntries)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |heart_rate_entries(br.com.williamfranco.synchealthapp.src.data.local.HeartRateEntryEntity).
              | Expected:
              |""".trimMargin() + _infoHeartRateEntries + """
              |
              | Found:
              |""".trimMargin() + _existingHeartRateEntries)
        }
        val _columnsDailyGoals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDailyGoals.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("stepsTarget", TableInfo.Column("stepsTarget", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("hydrationTargetMl", TableInfo.Column("hydrationTargetMl", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("heartRateMinBpm", TableInfo.Column("heartRateMinBpm", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("heartRateMaxBpm", TableInfo.Column("heartRateMaxBpm", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("heartRateRecordIntervalMinutes",
            TableInfo.Column("heartRateRecordIntervalMinutes", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("hydrationReminderIntervalMinutes",
            TableInfo.Column("hydrationReminderIntervalMinutes", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("sleepTargetMinutes", TableInfo.Column("sleepTargetMinutes",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("workoutWeeklySessions", TableInfo.Column("workoutWeeklySessions",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyGoals.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDailyGoals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesDailyGoals: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoDailyGoals: TableInfo = TableInfo("daily_goals", _columnsDailyGoals,
            _foreignKeysDailyGoals, _indicesDailyGoals)
        val _existingDailyGoals: TableInfo = read(connection, "daily_goals")
        if (!_infoDailyGoals.equals(_existingDailyGoals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |daily_goals(br.com.williamfranco.synchealthapp.src.data.local.DailyGoalsEntity).
              | Expected:
              |""".trimMargin() + _infoDailyGoals + """
              |
              | Found:
              |""".trimMargin() + _existingDailyGoals)
        }
        val _columnsSleepSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSleepSessions.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("startTime", TableInfo.Column("startTime", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("endTime", TableInfo.Column("endTime", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("totalMinutes", TableInfo.Column("totalMinutes", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("deepMinutes", TableInfo.Column("deepMinutes", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("lightMinutes", TableInfo.Column("lightMinutes", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("remMinutes", TableInfo.Column("remMinutes", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("source", TableInfo.Column("source", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepSessions.put("synced", TableInfo.Column("synced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSleepSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSleepSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSleepSessions: TableInfo = TableInfo("sleep_sessions", _columnsSleepSessions,
            _foreignKeysSleepSessions, _indicesSleepSessions)
        val _existingSleepSessions: TableInfo = read(connection, "sleep_sessions")
        if (!_infoSleepSessions.equals(_existingSleepSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |sleep_sessions(br.com.williamfranco.synchealthapp.src.data.local.SleepSessionEntity).
              | Expected:
              |""".trimMargin() + _infoSleepSessions + """
              |
              | Found:
              |""".trimMargin() + _existingSleepSessions)
        }
        val _columnsWorkoutSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWorkoutSessions.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("type", TableInfo.Column("type", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("startTime", TableInfo.Column("startTime", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("endTime", TableInfo.Column("endTime", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("durationMinutes", TableInfo.Column("durationMinutes",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("distanceMeters", TableInfo.Column("distanceMeters", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("avgHeartRateBpm", TableInfo.Column("avgHeartRateBpm",
            "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("calories", TableInfo.Column("calories", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("gpsSource", TableInfo.Column("gpsSource", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("synced", TableInfo.Column("synced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWorkoutSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWorkoutSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWorkoutSessions: TableInfo = TableInfo("workout_sessions", _columnsWorkoutSessions,
            _foreignKeysWorkoutSessions, _indicesWorkoutSessions)
        val _existingWorkoutSessions: TableInfo = read(connection, "workout_sessions")
        if (!_infoWorkoutSessions.equals(_existingWorkoutSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |workout_sessions(br.com.williamfranco.synchealthapp.src.data.local.WorkoutSessionEntity).
              | Expected:
              |""".trimMargin() + _infoWorkoutSessions + """
              |
              | Found:
              |""".trimMargin() + _existingWorkoutSessions)
        }
        val _columnsPendingSync: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPendingSync.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPendingSync.put("eventJson", TableInfo.Column("eventJson", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPendingSync.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPendingSync.put("retryCount", TableInfo.Column("retryCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPendingSync: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPendingSync: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPendingSync: TableInfo = TableInfo("pending_sync", _columnsPendingSync,
            _foreignKeysPendingSync, _indicesPendingSync)
        val _existingPendingSync: TableInfo = read(connection, "pending_sync")
        if (!_infoPendingSync.equals(_existingPendingSync)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |pending_sync(br.com.williamfranco.synchealthapp.src.data.local.PendingSyncEntity).
              | Expected:
              |""".trimMargin() + _infoPendingSync + """
              |
              | Found:
              |""".trimMargin() + _existingPendingSync)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "step_entries",
        "hydration_entries", "heart_rate_entries", "daily_goals", "sleep_sessions",
        "workout_sessions", "pending_sync")
  }

  public override fun clearAllTables() {
    super.performClear(false, "step_entries", "hydration_entries", "heart_rate_entries",
        "daily_goals", "sleep_sessions", "workout_sessions", "pending_sync")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(StepEntryDao::class, StepEntryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(HydrationEntryDao::class, HydrationEntryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(HeartRateEntryDao::class, HeartRateEntryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(DailyGoalsDao::class, DailyGoalsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SleepSessionDao::class, SleepSessionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(WorkoutSessionDao::class, WorkoutSessionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(PendingSyncDao::class, PendingSyncDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun stepEntryDao(): StepEntryDao = _stepEntryDao.value

  public override fun hydrationEntryDao(): HydrationEntryDao = _hydrationEntryDao.value

  public override fun heartRateEntryDao(): HeartRateEntryDao = _heartRateEntryDao.value

  public override fun dailyGoalsDao(): DailyGoalsDao = _dailyGoalsDao.value

  public override fun sleepSessionDao(): SleepSessionDao = _sleepSessionDao.value

  public override fun workoutSessionDao(): WorkoutSessionDao = _workoutSessionDao.value

  public override fun pendingSyncDao(): PendingSyncDao = _pendingSyncDao.value
}
