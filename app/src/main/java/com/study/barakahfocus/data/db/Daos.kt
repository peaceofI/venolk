package com.study.barakahfocus.data.db

import androidx.room.*
import com.study.barakahfocus.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name ASC") fun getAll(): Flow<List<Subject>>
    @Query("SELECT * FROM subjects WHERE id = :id") suspend fun getById(id: Long): Subject?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(s: Subject): Long
    @Update suspend fun update(s: Subject)
    @Delete suspend fun delete(s: Subject)
    @Query("UPDATE subjects SET totalStudyMinutes=totalStudyMinutes+:m, sessionCount=sessionCount+1 WHERE id=:id")
    suspend fun addStudyTime(id: Long, m: Int)
}

@Dao interface PomodoroSessionDao {
    @Query("SELECT * FROM pomodoro_sessions ORDER BY completedAt DESC LIMIT 20") fun getRecent(): Flow<List<PomodoroSession>>
    @Query("SELECT COALESCE(SUM(durationMinutes),0) FROM pomodoro_sessions WHERE completedAt>=:start AND sessionType='FOCUS'") fun getTodayMinutes(start: Long): Flow<Int>
    @Query("SELECT COALESCE(SUM(durationMinutes),0) FROM pomodoro_sessions WHERE completedAt BETWEEN :s AND :e AND sessionType='FOCUS'") suspend fun getMinutesRange(s: Long, e: Long): Int
    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE completedAt>=:start AND sessionType='FOCUS' AND wasCompleted=1") fun getTodayCount(start: Long): Flow<Int>
    @Insert suspend fun insert(s: PomodoroSession): Long
}

@Dao interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY priority DESC, deadline ASC") fun getAll(): Flow<List<Task>>
    @Query("SELECT * FROM tasks WHERE isCompleted=0 ORDER BY priority DESC, deadline ASC") fun getPending(): Flow<List<Task>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(t: Task): Long
    @Update suspend fun update(t: Task)
    @Delete suspend fun delete(t: Task)
    @Query("UPDATE tasks SET isCompleted=:c WHERE id=:id") suspend fun setCompleted(id: Long, c: Boolean)
}

@Dao interface FlashcardDao {
    @Query("SELECT * FROM flashcards WHERE subjectId=:sid ORDER BY createdAt DESC") fun getBySubject(sid: Long): Flow<List<Flashcard>>
    @Query("SELECT * FROM flashcards WHERE nextReviewDate<=:now ORDER BY nextReviewDate ASC") fun getDue(now: Long): Flow<List<Flashcard>>
    @Query("SELECT COUNT(*) FROM flashcards WHERE nextReviewDate<=:now") fun getDueCount(now: Long): Flow<Int>
    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC") fun getAll(): Flow<List<Flashcard>>
    @Query("SELECT * FROM flashcards WHERE subjectId=:sid") suspend fun getAllBySubjectOnce(sid: Long): List<Flashcard>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(f: Flashcard): Long
    @Update suspend fun update(f: Flashcard)
    @Delete suspend fun delete(f: Flashcard)
}

@Dao interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC") fun getAll(): Flow<List<Note>>
    @Query("SELECT * FROM notes WHERE title LIKE '%'||:q||'%' OR content LIKE '%'||:q||'%' ORDER BY updatedAt DESC") fun search(q: String): Flow<List<Note>>
    @Query("SELECT * FROM notes WHERE id=:id") suspend fun getById(id: Long): Note?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(n: Note): Long
    @Update suspend fun update(n: Note)
    @Delete suspend fun delete(n: Note)
}

@Dao interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour ASC, minute ASC") fun getAll(): Flow<List<Alarm>>
    @Query("SELECT * FROM alarms WHERE isEnabled=1") suspend fun getEnabled(): List<Alarm>
    @Query("SELECT * FROM alarms WHERE id=:id") suspend fun getById(id: Long): Alarm?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(a: Alarm): Long
    @Update suspend fun update(a: Alarm)
    @Delete suspend fun delete(a: Alarm)
    @Query("UPDATE alarms SET isEnabled=:e WHERE id=:id") suspend fun setEnabled(id: Long, e: Boolean)
}

@Dao interface UserStatsDao {
    @Query("SELECT * FROM user_stats WHERE id=1") fun get(): Flow<UserStats?>
    @Query("SELECT * FROM user_stats WHERE id=1") suspend fun getOnce(): UserStats?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(s: UserStats)
    @Update suspend fun update(s: UserStats)
    @Query("UPDATE user_stats SET totalPoints=totalPoints+:p WHERE id=1") suspend fun addPoints(p: Int)
}
