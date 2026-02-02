package com.example.safetyreport.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PendingReportDao_Impl implements PendingReportDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PendingReportEntity> __insertionAdapterOfPendingReportEntity;

  private final EntityDeletionOrUpdateAdapter<PendingReportEntity> __deletionAdapterOfPendingReportEntity;

  private final EntityDeletionOrUpdateAdapter<PendingReportEntity> __updateAdapterOfPendingReportEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeletePendingReportById;

  private final SharedSQLiteStatement __preparedStmtOfIncrementRetryCount;

  public PendingReportDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPendingReportEntity = new EntityInsertionAdapter<PendingReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `pending_reports` (`localId`,`date`,`location`,`incidentType`,`hazardDescription`,`riskCategory`,`department`,`reporterName`,`reporterEmail`,`contactNumber`,`photoPath`,`timestamp`,`retryCount`,`lastAttempt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PendingReportEntity entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindString(2, entity.getDate());
        statement.bindString(3, entity.getLocation());
        statement.bindString(4, entity.getIncidentType());
        statement.bindString(5, entity.getHazardDescription());
        statement.bindString(6, entity.getRiskCategory());
        statement.bindString(7, entity.getDepartment());
        statement.bindString(8, entity.getReporterName());
        statement.bindString(9, entity.getReporterEmail());
        statement.bindString(10, entity.getContactNumber());
        statement.bindString(11, entity.getPhotoPath());
        statement.bindLong(12, entity.getTimestamp());
        statement.bindLong(13, entity.getRetryCount());
        statement.bindLong(14, entity.getLastAttempt());
      }
    };
    this.__deletionAdapterOfPendingReportEntity = new EntityDeletionOrUpdateAdapter<PendingReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `pending_reports` WHERE `localId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PendingReportEntity entity) {
        statement.bindLong(1, entity.getLocalId());
      }
    };
    this.__updateAdapterOfPendingReportEntity = new EntityDeletionOrUpdateAdapter<PendingReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `pending_reports` SET `localId` = ?,`date` = ?,`location` = ?,`incidentType` = ?,`hazardDescription` = ?,`riskCategory` = ?,`department` = ?,`reporterName` = ?,`reporterEmail` = ?,`contactNumber` = ?,`photoPath` = ?,`timestamp` = ?,`retryCount` = ?,`lastAttempt` = ? WHERE `localId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PendingReportEntity entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindString(2, entity.getDate());
        statement.bindString(3, entity.getLocation());
        statement.bindString(4, entity.getIncidentType());
        statement.bindString(5, entity.getHazardDescription());
        statement.bindString(6, entity.getRiskCategory());
        statement.bindString(7, entity.getDepartment());
        statement.bindString(8, entity.getReporterName());
        statement.bindString(9, entity.getReporterEmail());
        statement.bindString(10, entity.getContactNumber());
        statement.bindString(11, entity.getPhotoPath());
        statement.bindLong(12, entity.getTimestamp());
        statement.bindLong(13, entity.getRetryCount());
        statement.bindLong(14, entity.getLastAttempt());
        statement.bindLong(15, entity.getLocalId());
      }
    };
    this.__preparedStmtOfDeletePendingReportById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM pending_reports WHERE localId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementRetryCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE pending_reports SET retryCount = retryCount + 1, lastAttempt = ? WHERE localId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertPendingReport(final PendingReportEntity report,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPendingReportEntity.insertAndReturnId(report);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletePendingReport(final PendingReportEntity report,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPendingReportEntity.handle(report);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updatePendingReport(final PendingReportEntity report,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPendingReportEntity.handle(report);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletePendingReportById(final long id,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeletePendingReportById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeletePendingReportById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementRetryCount(final long id, final long timestamp,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementRetryCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, timestamp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementRetryCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PendingReportEntity>> getAllPendingReports() {
    final String _sql = "SELECT * FROM pending_reports ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pending_reports"}, new Callable<List<PendingReportEntity>>() {
      @Override
      @NonNull
      public List<PendingReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfRetryCount = CursorUtil.getColumnIndexOrThrow(_cursor, "retryCount");
          final int _cursorIndexOfLastAttempt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastAttempt");
          final List<PendingReportEntity> _result = new ArrayList<PendingReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PendingReportEntity _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpIncidentType;
            _tmpIncidentType = _cursor.getString(_cursorIndexOfIncidentType);
            final String _tmpHazardDescription;
            _tmpHazardDescription = _cursor.getString(_cursorIndexOfHazardDescription);
            final String _tmpRiskCategory;
            _tmpRiskCategory = _cursor.getString(_cursorIndexOfRiskCategory);
            final String _tmpDepartment;
            _tmpDepartment = _cursor.getString(_cursorIndexOfDepartment);
            final String _tmpReporterName;
            _tmpReporterName = _cursor.getString(_cursorIndexOfReporterName);
            final String _tmpReporterEmail;
            _tmpReporterEmail = _cursor.getString(_cursorIndexOfReporterEmail);
            final String _tmpContactNumber;
            _tmpContactNumber = _cursor.getString(_cursorIndexOfContactNumber);
            final String _tmpPhotoPath;
            _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpRetryCount;
            _tmpRetryCount = _cursor.getInt(_cursorIndexOfRetryCount);
            final long _tmpLastAttempt;
            _tmpLastAttempt = _cursor.getLong(_cursorIndexOfLastAttempt);
            _item = new PendingReportEntity(_tmpLocalId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoPath,_tmpTimestamp,_tmpRetryCount,_tmpLastAttempt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getPendingReportById(final long id,
      final Continuation<? super PendingReportEntity> $completion) {
    final String _sql = "SELECT * FROM pending_reports WHERE localId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PendingReportEntity>() {
      @Override
      @Nullable
      public PendingReportEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfRetryCount = CursorUtil.getColumnIndexOrThrow(_cursor, "retryCount");
          final int _cursorIndexOfLastAttempt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastAttempt");
          final PendingReportEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpIncidentType;
            _tmpIncidentType = _cursor.getString(_cursorIndexOfIncidentType);
            final String _tmpHazardDescription;
            _tmpHazardDescription = _cursor.getString(_cursorIndexOfHazardDescription);
            final String _tmpRiskCategory;
            _tmpRiskCategory = _cursor.getString(_cursorIndexOfRiskCategory);
            final String _tmpDepartment;
            _tmpDepartment = _cursor.getString(_cursorIndexOfDepartment);
            final String _tmpReporterName;
            _tmpReporterName = _cursor.getString(_cursorIndexOfReporterName);
            final String _tmpReporterEmail;
            _tmpReporterEmail = _cursor.getString(_cursorIndexOfReporterEmail);
            final String _tmpContactNumber;
            _tmpContactNumber = _cursor.getString(_cursorIndexOfContactNumber);
            final String _tmpPhotoPath;
            _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpRetryCount;
            _tmpRetryCount = _cursor.getInt(_cursorIndexOfRetryCount);
            final long _tmpLastAttempt;
            _tmpLastAttempt = _cursor.getLong(_cursorIndexOfLastAttempt);
            _result = new PendingReportEntity(_tmpLocalId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoPath,_tmpTimestamp,_tmpRetryCount,_tmpLastAttempt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM pending_reports";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
