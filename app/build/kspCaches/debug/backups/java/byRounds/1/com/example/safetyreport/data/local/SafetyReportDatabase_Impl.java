package com.example.safetyreport.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SafetyReportDatabase_Impl extends SafetyReportDatabase {
  private volatile SafetyReportDao _safetyReportDao;

  private volatile PendingReportDao _pendingReportDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `safety_reports` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `location` TEXT NOT NULL, `incidentType` TEXT NOT NULL, `hazardDescription` TEXT NOT NULL, `riskCategory` TEXT NOT NULL, `department` TEXT NOT NULL, `reporterName` TEXT NOT NULL, `reporterEmail` TEXT NOT NULL, `contactNumber` TEXT NOT NULL, `photoUrl` TEXT NOT NULL, `status` TEXT NOT NULL, `statusComment` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isSynced` INTEGER NOT NULL, `lastModified` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `pending_reports` (`localId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `location` TEXT NOT NULL, `incidentType` TEXT NOT NULL, `hazardDescription` TEXT NOT NULL, `riskCategory` TEXT NOT NULL, `department` TEXT NOT NULL, `reporterName` TEXT NOT NULL, `reporterEmail` TEXT NOT NULL, `contactNumber` TEXT NOT NULL, `photoPath` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `retryCount` INTEGER NOT NULL, `lastAttempt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ed42e08ae1f231409a6dfda6c527055d')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `safety_reports`");
        db.execSQL("DROP TABLE IF EXISTS `pending_reports`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsSafetyReports = new HashMap<String, TableInfo.Column>(16);
        _columnsSafetyReports.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("location", new TableInfo.Column("location", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("incidentType", new TableInfo.Column("incidentType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("hazardDescription", new TableInfo.Column("hazardDescription", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("riskCategory", new TableInfo.Column("riskCategory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("department", new TableInfo.Column("department", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("reporterName", new TableInfo.Column("reporterName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("reporterEmail", new TableInfo.Column("reporterEmail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("contactNumber", new TableInfo.Column("contactNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("photoUrl", new TableInfo.Column("photoUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("statusComment", new TableInfo.Column("statusComment", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("isSynced", new TableInfo.Column("isSynced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSafetyReports.put("lastModified", new TableInfo.Column("lastModified", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSafetyReports = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSafetyReports = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSafetyReports = new TableInfo("safety_reports", _columnsSafetyReports, _foreignKeysSafetyReports, _indicesSafetyReports);
        final TableInfo _existingSafetyReports = TableInfo.read(db, "safety_reports");
        if (!_infoSafetyReports.equals(_existingSafetyReports)) {
          return new RoomOpenHelper.ValidationResult(false, "safety_reports(com.example.safetyreport.data.local.SafetyReportEntity).\n"
                  + " Expected:\n" + _infoSafetyReports + "\n"
                  + " Found:\n" + _existingSafetyReports);
        }
        final HashMap<String, TableInfo.Column> _columnsPendingReports = new HashMap<String, TableInfo.Column>(14);
        _columnsPendingReports.put("localId", new TableInfo.Column("localId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("location", new TableInfo.Column("location", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("incidentType", new TableInfo.Column("incidentType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("hazardDescription", new TableInfo.Column("hazardDescription", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("riskCategory", new TableInfo.Column("riskCategory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("department", new TableInfo.Column("department", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("reporterName", new TableInfo.Column("reporterName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("reporterEmail", new TableInfo.Column("reporterEmail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("contactNumber", new TableInfo.Column("contactNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("photoPath", new TableInfo.Column("photoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("retryCount", new TableInfo.Column("retryCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingReports.put("lastAttempt", new TableInfo.Column("lastAttempt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPendingReports = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPendingReports = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPendingReports = new TableInfo("pending_reports", _columnsPendingReports, _foreignKeysPendingReports, _indicesPendingReports);
        final TableInfo _existingPendingReports = TableInfo.read(db, "pending_reports");
        if (!_infoPendingReports.equals(_existingPendingReports)) {
          return new RoomOpenHelper.ValidationResult(false, "pending_reports(com.example.safetyreport.data.local.PendingReportEntity).\n"
                  + " Expected:\n" + _infoPendingReports + "\n"
                  + " Found:\n" + _existingPendingReports);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "ed42e08ae1f231409a6dfda6c527055d", "50d0f00298fd1c7a00113bca99e381d2");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "safety_reports","pending_reports");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `safety_reports`");
      _db.execSQL("DELETE FROM `pending_reports`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(SafetyReportDao.class, SafetyReportDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PendingReportDao.class, PendingReportDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public SafetyReportDao safetyReportDao() {
    if (_safetyReportDao != null) {
      return _safetyReportDao;
    } else {
      synchronized(this) {
        if(_safetyReportDao == null) {
          _safetyReportDao = new SafetyReportDao_Impl(this);
        }
        return _safetyReportDao;
      }
    }
  }

  @Override
  public PendingReportDao pendingReportDao() {
    if (_pendingReportDao != null) {
      return _pendingReportDao;
    } else {
      synchronized(this) {
        if(_pendingReportDao == null) {
          _pendingReportDao = new PendingReportDao_Impl(this);
        }
        return _pendingReportDao;
      }
    }
  }
}
