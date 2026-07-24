package com.facesym.ai.data.local;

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
import com.facesym.ai.data.model.ScanResult;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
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
public final class ScanDao_Impl implements ScanDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ScanResult> __insertionAdapterOfScanResult;

  private final EntityDeletionOrUpdateAdapter<ScanResult> __deletionAdapterOfScanResult;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllScans;

  public ScanDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfScanResult = new EntityInsertionAdapter<ScanResult>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `scan_results` (`id`,`timestamp`,`asymmetryScore`,`severity`,`eyeAlignmentDiff`,`noseDeviation`,`lipAsymmetry`,`jawTilt`,`imagePath`,`notes`,`aiInsightsJson`,`detailsJson`,`heatmapJson`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScanResult entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindDouble(3, entity.getAsymmetryScore());
        statement.bindString(4, entity.getSeverity());
        statement.bindDouble(5, entity.getEyeAlignmentDiff());
        statement.bindDouble(6, entity.getNoseDeviation());
        statement.bindDouble(7, entity.getLipAsymmetry());
        statement.bindDouble(8, entity.getJawTilt());
        statement.bindString(9, entity.getImagePath());
        statement.bindString(10, entity.getNotes());
        statement.bindString(11, entity.getAiInsightsJson());
        statement.bindString(12, entity.getDetailsJson());
        statement.bindString(13, entity.getHeatmapJson());
      }
    };
    this.__deletionAdapterOfScanResult = new EntityDeletionOrUpdateAdapter<ScanResult>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `scan_results` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScanResult entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAllScans = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM scan_results";
        return _query;
      }
    };
  }

  @Override
  public Object insertScan(final ScanResult scan, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfScanResult.insertAndReturnId(scan);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteScan(final ScanResult scan, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfScanResult.handle(scan);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllScans(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllScans.acquire();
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
          __preparedStmtOfDeleteAllScans.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ScanResult>> getAllScans() {
    final String _sql = "SELECT * FROM scan_results ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scan_results"}, new Callable<List<ScanResult>>() {
      @Override
      @NonNull
      public List<ScanResult> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfAsymmetryScore = CursorUtil.getColumnIndexOrThrow(_cursor, "asymmetryScore");
          final int _cursorIndexOfSeverity = CursorUtil.getColumnIndexOrThrow(_cursor, "severity");
          final int _cursorIndexOfEyeAlignmentDiff = CursorUtil.getColumnIndexOrThrow(_cursor, "eyeAlignmentDiff");
          final int _cursorIndexOfNoseDeviation = CursorUtil.getColumnIndexOrThrow(_cursor, "noseDeviation");
          final int _cursorIndexOfLipAsymmetry = CursorUtil.getColumnIndexOrThrow(_cursor, "lipAsymmetry");
          final int _cursorIndexOfJawTilt = CursorUtil.getColumnIndexOrThrow(_cursor, "jawTilt");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfAiInsightsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "aiInsightsJson");
          final int _cursorIndexOfDetailsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "detailsJson");
          final int _cursorIndexOfHeatmapJson = CursorUtil.getColumnIndexOrThrow(_cursor, "heatmapJson");
          final List<ScanResult> _result = new ArrayList<ScanResult>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScanResult _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final float _tmpAsymmetryScore;
            _tmpAsymmetryScore = _cursor.getFloat(_cursorIndexOfAsymmetryScore);
            final String _tmpSeverity;
            _tmpSeverity = _cursor.getString(_cursorIndexOfSeverity);
            final float _tmpEyeAlignmentDiff;
            _tmpEyeAlignmentDiff = _cursor.getFloat(_cursorIndexOfEyeAlignmentDiff);
            final float _tmpNoseDeviation;
            _tmpNoseDeviation = _cursor.getFloat(_cursorIndexOfNoseDeviation);
            final float _tmpLipAsymmetry;
            _tmpLipAsymmetry = _cursor.getFloat(_cursorIndexOfLipAsymmetry);
            final float _tmpJawTilt;
            _tmpJawTilt = _cursor.getFloat(_cursorIndexOfJawTilt);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpAiInsightsJson;
            _tmpAiInsightsJson = _cursor.getString(_cursorIndexOfAiInsightsJson);
            final String _tmpDetailsJson;
            _tmpDetailsJson = _cursor.getString(_cursorIndexOfDetailsJson);
            final String _tmpHeatmapJson;
            _tmpHeatmapJson = _cursor.getString(_cursorIndexOfHeatmapJson);
            _item = new ScanResult(_tmpId,_tmpTimestamp,_tmpAsymmetryScore,_tmpSeverity,_tmpEyeAlignmentDiff,_tmpNoseDeviation,_tmpLipAsymmetry,_tmpJawTilt,_tmpImagePath,_tmpNotes,_tmpAiInsightsJson,_tmpDetailsJson,_tmpHeatmapJson);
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
  public Flow<List<ScanResult>> getRecentScans(final int limit) {
    final String _sql = "SELECT * FROM scan_results ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scan_results"}, new Callable<List<ScanResult>>() {
      @Override
      @NonNull
      public List<ScanResult> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfAsymmetryScore = CursorUtil.getColumnIndexOrThrow(_cursor, "asymmetryScore");
          final int _cursorIndexOfSeverity = CursorUtil.getColumnIndexOrThrow(_cursor, "severity");
          final int _cursorIndexOfEyeAlignmentDiff = CursorUtil.getColumnIndexOrThrow(_cursor, "eyeAlignmentDiff");
          final int _cursorIndexOfNoseDeviation = CursorUtil.getColumnIndexOrThrow(_cursor, "noseDeviation");
          final int _cursorIndexOfLipAsymmetry = CursorUtil.getColumnIndexOrThrow(_cursor, "lipAsymmetry");
          final int _cursorIndexOfJawTilt = CursorUtil.getColumnIndexOrThrow(_cursor, "jawTilt");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfAiInsightsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "aiInsightsJson");
          final int _cursorIndexOfDetailsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "detailsJson");
          final int _cursorIndexOfHeatmapJson = CursorUtil.getColumnIndexOrThrow(_cursor, "heatmapJson");
          final List<ScanResult> _result = new ArrayList<ScanResult>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScanResult _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final float _tmpAsymmetryScore;
            _tmpAsymmetryScore = _cursor.getFloat(_cursorIndexOfAsymmetryScore);
            final String _tmpSeverity;
            _tmpSeverity = _cursor.getString(_cursorIndexOfSeverity);
            final float _tmpEyeAlignmentDiff;
            _tmpEyeAlignmentDiff = _cursor.getFloat(_cursorIndexOfEyeAlignmentDiff);
            final float _tmpNoseDeviation;
            _tmpNoseDeviation = _cursor.getFloat(_cursorIndexOfNoseDeviation);
            final float _tmpLipAsymmetry;
            _tmpLipAsymmetry = _cursor.getFloat(_cursorIndexOfLipAsymmetry);
            final float _tmpJawTilt;
            _tmpJawTilt = _cursor.getFloat(_cursorIndexOfJawTilt);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpAiInsightsJson;
            _tmpAiInsightsJson = _cursor.getString(_cursorIndexOfAiInsightsJson);
            final String _tmpDetailsJson;
            _tmpDetailsJson = _cursor.getString(_cursorIndexOfDetailsJson);
            final String _tmpHeatmapJson;
            _tmpHeatmapJson = _cursor.getString(_cursorIndexOfHeatmapJson);
            _item = new ScanResult(_tmpId,_tmpTimestamp,_tmpAsymmetryScore,_tmpSeverity,_tmpEyeAlignmentDiff,_tmpNoseDeviation,_tmpLipAsymmetry,_tmpJawTilt,_tmpImagePath,_tmpNotes,_tmpAiInsightsJson,_tmpDetailsJson,_tmpHeatmapJson);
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
  public Object getScanById(final long id, final Continuation<? super ScanResult> $completion) {
    final String _sql = "SELECT * FROM scan_results WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ScanResult>() {
      @Override
      @Nullable
      public ScanResult call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfAsymmetryScore = CursorUtil.getColumnIndexOrThrow(_cursor, "asymmetryScore");
          final int _cursorIndexOfSeverity = CursorUtil.getColumnIndexOrThrow(_cursor, "severity");
          final int _cursorIndexOfEyeAlignmentDiff = CursorUtil.getColumnIndexOrThrow(_cursor, "eyeAlignmentDiff");
          final int _cursorIndexOfNoseDeviation = CursorUtil.getColumnIndexOrThrow(_cursor, "noseDeviation");
          final int _cursorIndexOfLipAsymmetry = CursorUtil.getColumnIndexOrThrow(_cursor, "lipAsymmetry");
          final int _cursorIndexOfJawTilt = CursorUtil.getColumnIndexOrThrow(_cursor, "jawTilt");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfAiInsightsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "aiInsightsJson");
          final int _cursorIndexOfDetailsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "detailsJson");
          final int _cursorIndexOfHeatmapJson = CursorUtil.getColumnIndexOrThrow(_cursor, "heatmapJson");
          final ScanResult _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final float _tmpAsymmetryScore;
            _tmpAsymmetryScore = _cursor.getFloat(_cursorIndexOfAsymmetryScore);
            final String _tmpSeverity;
            _tmpSeverity = _cursor.getString(_cursorIndexOfSeverity);
            final float _tmpEyeAlignmentDiff;
            _tmpEyeAlignmentDiff = _cursor.getFloat(_cursorIndexOfEyeAlignmentDiff);
            final float _tmpNoseDeviation;
            _tmpNoseDeviation = _cursor.getFloat(_cursorIndexOfNoseDeviation);
            final float _tmpLipAsymmetry;
            _tmpLipAsymmetry = _cursor.getFloat(_cursorIndexOfLipAsymmetry);
            final float _tmpJawTilt;
            _tmpJawTilt = _cursor.getFloat(_cursorIndexOfJawTilt);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpAiInsightsJson;
            _tmpAiInsightsJson = _cursor.getString(_cursorIndexOfAiInsightsJson);
            final String _tmpDetailsJson;
            _tmpDetailsJson = _cursor.getString(_cursorIndexOfDetailsJson);
            final String _tmpHeatmapJson;
            _tmpHeatmapJson = _cursor.getString(_cursorIndexOfHeatmapJson);
            _result = new ScanResult(_tmpId,_tmpTimestamp,_tmpAsymmetryScore,_tmpSeverity,_tmpEyeAlignmentDiff,_tmpNoseDeviation,_tmpLipAsymmetry,_tmpJawTilt,_tmpImagePath,_tmpNotes,_tmpAiInsightsJson,_tmpDetailsJson,_tmpHeatmapJson);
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
  public Object getScanCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM scan_results";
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
  public Object getAverageScore(final Continuation<? super Float> $completion) {
    final String _sql = "SELECT AVG(asymmetryScore) FROM scan_results";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Float>() {
      @Override
      @Nullable
      public Float call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Float _result;
          if (_cursor.moveToFirst()) {
            final Float _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getFloat(0);
            }
            _result = _tmp;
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
  public Object getBestScore(final Continuation<? super Float> $completion) {
    final String _sql = "SELECT MIN(asymmetryScore) FROM scan_results";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Float>() {
      @Override
      @Nullable
      public Float call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Float _result;
          if (_cursor.moveToFirst()) {
            final Float _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getFloat(0);
            }
            _result = _tmp;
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
