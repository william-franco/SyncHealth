package br.com.williamfranco.synchealthwear.src.`data`.local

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
public class WearDatabase_Impl : WearDatabase() {
  private val _todayStepsDao: Lazy<TodayStepsDao> = lazy {
    TodayStepsDao_Impl(this)
  }

  private val _todayHydrationDao: Lazy<TodayHydrationDao> = lazy {
    TodayHydrationDao_Impl(this)
  }

  private val _todayHeartRateDao: Lazy<TodayHeartRateDao> = lazy {
    TodayHeartRateDao_Impl(this)
  }

  private val _cachedGoalsDao: Lazy<CachedGoalsDao> = lazy {
    CachedGoalsDao_Impl(this)
  }

  private val _todaySleepDao: Lazy<TodaySleepDao> = lazy {
    TodaySleepDao_Impl(this)
  }

  private val _pendingEventDao: Lazy<PendingEventDao> = lazy {
    PendingEventDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2,
        "4a1ccb6a9cde4f1450f492c23785d702", "2630b3c8ec06eed14221b98d446fef98") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `today_steps` (`date` TEXT NOT NULL, `totalSteps` INTEGER NOT NULL, `goal` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`date`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `today_hydration` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `amountMl` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `today_heart_rate` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `bpm` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `isAlert` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `cached_goals` (`id` INTEGER NOT NULL, `stepsTarget` INTEGER NOT NULL, `hydrationTargetMl` INTEGER NOT NULL, `heartRateMinBpm` INTEGER NOT NULL, `heartRateMaxBpm` INTEGER NOT NULL, `heartRateRecordIntervalMinutes` INTEGER NOT NULL, `hydrationReminderIntervalMinutes` INTEGER NOT NULL, `sleepTargetMinutes` INTEGER NOT NULL, `workoutWeeklySessions` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `today_sleep` (`date` TEXT NOT NULL, `totalMinutes` INTEGER NOT NULL, `lastSessionId` TEXT, `deepMinutes` INTEGER NOT NULL, `lightMinutes` INTEGER NOT NULL, `remMinutes` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`date`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `pending_events` (`id` TEXT NOT NULL, `eventJson` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4a1ccb6a9cde4f1450f492c23785d702')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `today_steps`")
        connection.execSQL("DROP TABLE IF EXISTS `today_hydration`")
        connection.execSQL("DROP TABLE IF EXISTS `today_heart_rate`")
        connection.execSQL("DROP TABLE IF EXISTS `cached_goals`")
        connection.execSQL("DROP TABLE IF EXISTS `today_sleep`")
        connection.execSQL("DROP TABLE IF EXISTS `pending_events`")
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
        val _columnsTodaySteps: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTodaySteps.put("date", TableInfo.Column("date", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySteps.put("totalSteps", TableInfo.Column("totalSteps", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySteps.put("goal", TableInfo.Column("goal", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySteps.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTodaySteps: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTodaySteps: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTodaySteps: TableInfo = TableInfo("today_steps", _columnsTodaySteps,
            _foreignKeysTodaySteps, _indicesTodaySteps)
        val _existingTodaySteps: TableInfo = read(connection, "today_steps")
        if (!_infoTodaySteps.equals(_existingTodaySteps)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |today_steps(br.com.williamfranco.synchealthwear.src.data.local.TodayStepsEntity).
              | Expected:
              |""".trimMargin() + _infoTodaySteps + """
              |
              | Found:
              |""".trimMargin() + _existingTodaySteps)
        }
        val _columnsTodayHydration: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTodayHydration.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHydration.put("date", TableInfo.Column("date", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHydration.put("amountMl", TableInfo.Column("amountMl", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHydration.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTodayHydration: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTodayHydration: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTodayHydration: TableInfo = TableInfo("today_hydration", _columnsTodayHydration,
            _foreignKeysTodayHydration, _indicesTodayHydration)
        val _existingTodayHydration: TableInfo = read(connection, "today_hydration")
        if (!_infoTodayHydration.equals(_existingTodayHydration)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |today_hydration(br.com.williamfranco.synchealthwear.src.data.local.TodayHydrationEntity).
              | Expected:
              |""".trimMargin() + _infoTodayHydration + """
              |
              | Found:
              |""".trimMargin() + _existingTodayHydration)
        }
        val _columnsTodayHeartRate: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTodayHeartRate.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHeartRate.put("date", TableInfo.Column("date", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHeartRate.put("bpm", TableInfo.Column("bpm", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHeartRate.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodayHeartRate.put("isAlert", TableInfo.Column("isAlert", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTodayHeartRate: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTodayHeartRate: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTodayHeartRate: TableInfo = TableInfo("today_heart_rate", _columnsTodayHeartRate,
            _foreignKeysTodayHeartRate, _indicesTodayHeartRate)
        val _existingTodayHeartRate: TableInfo = read(connection, "today_heart_rate")
        if (!_infoTodayHeartRate.equals(_existingTodayHeartRate)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |today_heart_rate(br.com.williamfranco.synchealthwear.src.data.local.TodayHeartRateEntity).
              | Expected:
              |""".trimMargin() + _infoTodayHeartRate + """
              |
              | Found:
              |""".trimMargin() + _existingTodayHeartRate)
        }
        val _columnsCachedGoals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCachedGoals.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("stepsTarget", TableInfo.Column("stepsTarget", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("hydrationTargetMl", TableInfo.Column("hydrationTargetMl",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("heartRateMinBpm", TableInfo.Column("heartRateMinBpm", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("heartRateMaxBpm", TableInfo.Column("heartRateMaxBpm", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("heartRateRecordIntervalMinutes",
            TableInfo.Column("heartRateRecordIntervalMinutes", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("hydrationReminderIntervalMinutes",
            TableInfo.Column("hydrationReminderIntervalMinutes", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("sleepTargetMinutes", TableInfo.Column("sleepTargetMinutes",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("workoutWeeklySessions", TableInfo.Column("workoutWeeklySessions",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedGoals.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCachedGoals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCachedGoals: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCachedGoals: TableInfo = TableInfo("cached_goals", _columnsCachedGoals,
            _foreignKeysCachedGoals, _indicesCachedGoals)
        val _existingCachedGoals: TableInfo = read(connection, "cached_goals")
        if (!_infoCachedGoals.equals(_existingCachedGoals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |cached_goals(br.com.williamfranco.synchealthwear.src.data.local.CachedGoalsEntity).
              | Expected:
              |""".trimMargin() + _infoCachedGoals + """
              |
              | Found:
              |""".trimMargin() + _existingCachedGoals)
        }
        val _columnsTodaySleep: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTodaySleep.put("date", TableInfo.Column("date", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySleep.put("totalMinutes", TableInfo.Column("totalMinutes", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySleep.put("lastSessionId", TableInfo.Column("lastSessionId", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySleep.put("deepMinutes", TableInfo.Column("deepMinutes", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySleep.put("lightMinutes", TableInfo.Column("lightMinutes", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySleep.put("remMinutes", TableInfo.Column("remMinutes", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTodaySleep.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTodaySleep: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTodaySleep: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTodaySleep: TableInfo = TableInfo("today_sleep", _columnsTodaySleep,
            _foreignKeysTodaySleep, _indicesTodaySleep)
        val _existingTodaySleep: TableInfo = read(connection, "today_sleep")
        if (!_infoTodaySleep.equals(_existingTodaySleep)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |today_sleep(br.com.williamfranco.synchealthwear.src.data.local.TodaySleepEntity).
              | Expected:
              |""".trimMargin() + _infoTodaySleep + """
              |
              | Found:
              |""".trimMargin() + _existingTodaySleep)
        }
        val _columnsPendingEvents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPendingEvents.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPendingEvents.put("eventJson", TableInfo.Column("eventJson", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPendingEvents.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPendingEvents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPendingEvents: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPendingEvents: TableInfo = TableInfo("pending_events", _columnsPendingEvents,
            _foreignKeysPendingEvents, _indicesPendingEvents)
        val _existingPendingEvents: TableInfo = read(connection, "pending_events")
        if (!_infoPendingEvents.equals(_existingPendingEvents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |pending_events(br.com.williamfranco.synchealthwear.src.data.local.PendingEventEntity).
              | Expected:
              |""".trimMargin() + _infoPendingEvents + """
              |
              | Found:
              |""".trimMargin() + _existingPendingEvents)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "today_steps",
        "today_hydration", "today_heart_rate", "cached_goals", "today_sleep", "pending_events")
  }

  public override fun clearAllTables() {
    super.performClear(false, "today_steps", "today_hydration", "today_heart_rate", "cached_goals",
        "today_sleep", "pending_events")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(TodayStepsDao::class, TodayStepsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(TodayHydrationDao::class, TodayHydrationDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(TodayHeartRateDao::class, TodayHeartRateDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(CachedGoalsDao::class, CachedGoalsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(TodaySleepDao::class, TodaySleepDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(PendingEventDao::class, PendingEventDao_Impl.getRequiredConverters())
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

  public override fun todayStepsDao(): TodayStepsDao = _todayStepsDao.value

  public override fun todayHydrationDao(): TodayHydrationDao = _todayHydrationDao.value

  public override fun todayHeartRateDao(): TodayHeartRateDao = _todayHeartRateDao.value

  public override fun cachedGoalsDao(): CachedGoalsDao = _cachedGoalsDao.value

  public override fun todaySleepDao(): TodaySleepDao = _todaySleepDao.value

  public override fun pendingEventDao(): PendingEventDao = _pendingEventDao.value
}
