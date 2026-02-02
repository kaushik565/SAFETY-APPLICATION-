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
public final class SafetyReportDao_Impl implements SafetyReportDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SafetyReportEntity> __insertionAdapterOfSafetyReportEntity;

  private final EntityDeletionOrUpdateAdapter<SafetyReportEntity> __deletionAdapterOfSafetyReportEntity;

  private final EntityDeletionOrUpdateAdapter<SafetyReportEntity> __updateAdapterOfSafetyReportEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllReports;

  public SafetyReportDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSafetyReportEntity = new EntityInsertionAdapter<SafetyReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `safety_reports` (`id`,`date`,`location`,`incidentType`,`hazardDescription`,`riskCategory`,`department`,`reporterName`,`reporterEmail`,`contactNumber`,`photoUrl`,`status`,`statusComment`,`timestamp`,`isSynced`,`lastModified`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SafetyReportEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindString(3, entity.getLocation());
        statement.bindString(4, entity.getIncidentType());
        statement.bindString(5, entity.getHazardDescription());
        statement.bindString(6, entity.getRiskCategory());
        statement.bindString(7, entity.getDepartment());
        statement.bindString(8, entity.getReporterName());
        statement.bindString(9, entity.getReporterEmail());
        statement.bindString(10, entity.getContactNumber());
        statement.bindString(11, entity.getPhotoUrl());
        statement.bindString(12, entity.getStatus());
        statement.bindString(13, entity.getStatusComment());
        statement.bindLong(14, entity.getTimestamp());
        final int _tmp = entity.isSynced() ? 1 : 0;
        statement.bindLong(15, _tmp);
        statement.bindLong(16, entity.getLastModified());
      }
    };
    this.__deletionAdapterOfSafetyReportEntity = new EntityDeletionOrUpdateAdapter<SafetyReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `safety_reports` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SafetyReportEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__updateAdapterOfSafetyReportEntity = new EntityDeletionOrUpdateAdapter<SafetyReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `safety_reports` SET `id` = ?,`date` = ?,`location` = ?,`incidentType` = ?,`hazardDescription` = ?,`riskCategory` = ?,`department` = ?,`reporterName` = ?,`reporterEmail` = ?,`contactNumber` = ?,`photoUrl` = ?,`status` = ?,`statusComment` = ?,`timestamp` = ?,`isSynced` = ?,`lastModified` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SafetyReportEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindString(3, entity.getLocation());
        statement.bindString(4, entity.getIncidentType());
        statement.bindString(5, entity.getHazardDescription());
        statement.bindString(6, entity.getRiskCategory());
        statement.bindString(7, entity.getDepartment());
        statement.bindString(8, entity.getReporterName());
        statement.bindString(9, entity.getReporterEmail());
        statement.bindString(10, entity.getContactNumber());
        statement.bindString(11, entity.getPhotoUrl());
        statement.bindString(12, entity.getStatus());
        statement.bindString(13, entity.getStatusComment());
        statement.bindLong(14, entity.getTimestamp());
        final int _tmp = entity.isSynced() ? 1 : 0;
        statement.bindLong(15, _tmp);
        statement.bindLong(16, entity.getLastModified());
        statement.bindString(17, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAllReports = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM safety_reports";
        return _query;
      }
    };
  }

  @Override
  public Object insertReport(final SafetyReportEntity report,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSafetyReportEntity.insert(report);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertReports(final List<SafetyReportEntity> reports,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSafetyReportEntity.insert(reports);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteReport(final SafetyReportEntity report,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSafetyReportEntity.handle(report);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateReport(final SafetyReportEntity report,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSafetyReportEntity.handle(report);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllReports(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllReports.acquire();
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
          __preparedStmtOfDeleteAllReports.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SafetyReportEntity>> getAllReports() {
    final String _sql = "SELECT * FROM safety_reports ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"safety_reports"}, new Callable<List<SafetyReportEntity>>() {
      @Override
      @NonNull
      public List<SafetyReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "photoUrl");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfStatusComment = CursorUtil.getColumnIndexOrThrow(_cursor, "statusComment");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModified");
          final List<SafetyReportEntity> _result = new ArrayList<SafetyReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SafetyReportEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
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
            final String _tmpPhotoUrl;
            _tmpPhotoUrl = _cursor.getString(_cursorIndexOfPhotoUrl);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpStatusComment;
            _tmpStatusComment = _cursor.getString(_cursorIndexOfStatusComment);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            _item = new SafetyReportEntity(_tmpId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoUrl,_tmpStatus,_tmpStatusComment,_tmpTimestamp,_tmpIsSynced,_tmpLastModified);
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
  public Flow<List<SafetyReportEntity>> getReportsByEmail(final String email) {
    final String _sql = "SELECT * FROM safety_reports WHERE reporterEmail = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, email);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"safety_reports"}, new Callable<List<SafetyReportEntity>>() {
      @Override
      @NonNull
      public List<SafetyReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "photoUrl");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfStatusComment = CursorUtil.getColumnIndexOrThrow(_cursor, "statusComment");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModified");
          final List<SafetyReportEntity> _result = new ArrayList<SafetyReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SafetyReportEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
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
            final String _tmpPhotoUrl;
            _tmpPhotoUrl = _cursor.getString(_cursorIndexOfPhotoUrl);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpStatusComment;
            _tmpStatusComment = _cursor.getString(_cursorIndexOfStatusComment);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            _item = new SafetyReportEntity(_tmpId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoUrl,_tmpStatus,_tmpStatusComment,_tmpTimestamp,_tmpIsSynced,_tmpLastModified);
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
  public Object getReportById(final String reportId,
      final Continuation<? super SafetyReportEntity> $completion) {
    final String _sql = "SELECT * FROM safety_reports WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, reportId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SafetyReportEntity>() {
      @Override
      @Nullable
      public SafetyReportEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "photoUrl");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfStatusComment = CursorUtil.getColumnIndexOrThrow(_cursor, "statusComment");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModified");
          final SafetyReportEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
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
            final String _tmpPhotoUrl;
            _tmpPhotoUrl = _cursor.getString(_cursorIndexOfPhotoUrl);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpStatusComment;
            _tmpStatusComment = _cursor.getString(_cursorIndexOfStatusComment);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            _result = new SafetyReportEntity(_tmpId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoUrl,_tmpStatus,_tmpStatusComment,_tmpTimestamp,_tmpIsSynced,_tmpLastModified);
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
  public Object getReportsCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM safety_reports";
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

  @Override
  public Flow<List<SafetyReportEntity>> getReportsByRisk(final String riskCategory) {
    final String _sql = "SELECT * FROM safety_reports WHERE riskCategory = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, riskCategory);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"safety_reports"}, new Callable<List<SafetyReportEntity>>() {
      @Override
      @NonNull
      public List<SafetyReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "photoUrl");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfStatusComment = CursorUtil.getColumnIndexOrThrow(_cursor, "statusComment");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModified");
          final List<SafetyReportEntity> _result = new ArrayList<SafetyReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SafetyReportEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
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
            final String _tmpPhotoUrl;
            _tmpPhotoUrl = _cursor.getString(_cursorIndexOfPhotoUrl);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpStatusComment;
            _tmpStatusComment = _cursor.getString(_cursorIndexOfStatusComment);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            _item = new SafetyReportEntity(_tmpId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoUrl,_tmpStatus,_tmpStatusComment,_tmpTimestamp,_tmpIsSynced,_tmpLastModified);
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
  public Flow<List<SafetyReportEntity>> getReportsByStatus(final String status) {
    final String _sql = "SELECT * FROM safety_reports WHERE status = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, status);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"safety_reports"}, new Callable<List<SafetyReportEntity>>() {
      @Override
      @NonNull
      public List<SafetyReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "photoUrl");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfStatusComment = CursorUtil.getColumnIndexOrThrow(_cursor, "statusComment");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModified");
          final List<SafetyReportEntity> _result = new ArrayList<SafetyReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SafetyReportEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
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
            final String _tmpPhotoUrl;
            _tmpPhotoUrl = _cursor.getString(_cursorIndexOfPhotoUrl);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpStatusComment;
            _tmpStatusComment = _cursor.getString(_cursorIndexOfStatusComment);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            _item = new SafetyReportEntity(_tmpId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoUrl,_tmpStatus,_tmpStatusComment,_tmpTimestamp,_tmpIsSynced,_tmpLastModified);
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
  public Flow<List<SafetyReportEntity>> getReportsByDepartment(final String department) {
    final String _sql = "SELECT * FROM safety_reports WHERE department = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, department);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"safety_reports"}, new Callable<List<SafetyReportEntity>>() {
      @Override
      @NonNull
      public List<SafetyReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfIncidentType = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentType");
          final int _cursorIndexOfHazardDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "hazardDescription");
          final int _cursorIndexOfRiskCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "riskCategory");
          final int _cursorIndexOfDepartment = CursorUtil.getColumnIndexOrThrow(_cursor, "department");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfReporterEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterEmail");
          final int _cursorIndexOfContactNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "contactNumber");
          final int _cursorIndexOfPhotoUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "photoUrl");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfStatusComment = CursorUtil.getColumnIndexOrThrow(_cursor, "statusComment");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModified");
          final List<SafetyReportEntity> _result = new ArrayList<SafetyReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SafetyReportEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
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
            final String _tmpPhotoUrl;
            _tmpPhotoUrl = _cursor.getString(_cursorIndexOfPhotoUrl);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpStatusComment;
            _tmpStatusComment = _cursor.getString(_cursorIndexOfStatusComment);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            _item = new SafetyReportEntity(_tmpId,_tmpDate,_tmpLocation,_tmpIncidentType,_tmpHazardDescription,_tmpRiskCategory,_tmpDepartment,_tmpReporterName,_tmpReporterEmail,_tmpContactNumber,_tmpPhotoUrl,_tmpStatus,_tmpStatusComment,_tmpTimestamp,_tmpIsSynced,_tmpLastModified);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
