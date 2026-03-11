package com.study.barakahfocus.data.repository

import com.study.barakahfocus.data.db.*
import com.study.barakahfocus.data.model.*
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class AppRepository @Inject constructor(
    private val subjectDao: SubjectDao,
    private val sessionDao: PomodoroSessionDao,
    private val taskDao: TaskDao,
    private val flashcardDao: FlashcardDao,
    private val noteDao: NoteDao,
    private val alarmDao: AlarmDao,
    private val statsDao: UserStatsDao
) {
    // ── Subjects ─────────────────────────────────────────────────
    fun getAllSubjects()            = subjectDao.getAll()
    suspend fun getSubjectById(id: Long) = subjectDao.getById(id)
    suspend fun insertSubject(s: Subject) = subjectDao.insert(s)
    suspend fun updateSubject(s: Subject) = subjectDao.update(s)
    suspend fun deleteSubject(s: Subject) = subjectDao.delete(s)

    // ── Sessions ──────────────────────────────────────────────────
    fun getRecentSessions()        = sessionDao.getRecent()
    fun getTodayMinutes()          = sessionDao.getTodayMinutes(todayStart())
    fun getTodayCount()            = sessionDao.getTodayCount(todayStart())

    suspend fun insertSession(s: PomodoroSession): Long {
        val id = sessionDao.insert(s)
        if (s.wasCompleted && s.sessionType == "FOCUS") {
            if (s.subjectId > 0) subjectDao.addStudyTime(s.subjectId, s.durationMinutes)
            awardPoints(10)
            updateStreak()
        }
        return id
    }

    // ── Tasks ─────────────────────────────────────────────────────
    fun getAllTasks()               = taskDao.getAll()
    fun getPendingTasks()          = taskDao.getPending()
    suspend fun insertTask(t: Task) = taskDao.insert(t)
    suspend fun updateTask(t: Task) = taskDao.update(t)
    suspend fun deleteTask(t: Task) = taskDao.delete(t)
    suspend fun completeTask(id: Long) { taskDao.setCompleted(id, true); awardPoints(15) }

    // ── Flashcards ────────────────────────────────────────────────
    fun getFlashcardsBySubject(sid: Long) = flashcardDao.getBySubject(sid)
    fun getDueFlashcards()         = flashcardDao.getDue(System.currentTimeMillis())
    fun getDueCount()              = flashcardDao.getDueCount(System.currentTimeMillis())
    fun getAllFlashcards()         = flashcardDao.getAll()
    suspend fun insertFlashcard(f: Flashcard) = flashcardDao.insert(f)
    suspend fun deleteFlashcard(f: Flashcard) = flashcardDao.delete(f)
    suspend fun getCramCards(subjectId: Long) = flashcardDao.getAllBySubjectOnce(subjectId)

    /** SM-2 Algorithm */
    suspend fun reviewFlashcard(card: Flashcard, rating: SrsRating): Flashcard {
        val dayMs = 86_400_000L
        var ef = card.easeFactor
        var interval = card.intervalDays
        var reps = card.repetitions
        when (rating) {
            SrsRating.AGAIN -> { reps = 0; interval = 1;    ef = maxOf(1.3f, ef - 0.20f) }
            SrsRating.HARD  -> { reps++; interval = maxOf(1, (interval * 1.2f).roundToInt()); ef = maxOf(1.3f, ef - 0.15f) }
            SrsRating.GOOD  -> { reps++; interval = if (reps <= 1) 1 else if (reps == 2) 6 else (interval * ef).roundToInt() }
            SrsRating.EASY  -> { reps++; interval = if (reps <= 1) 4 else if (reps == 2) 10 else (interval * ef * 1.3f).roundToInt(); ef = minOf(2.5f, ef + 0.10f) }
        }
        val updated = card.copy(easeFactor = ef, intervalDays = interval, repetitions = reps,
            nextReviewDate = System.currentTimeMillis() + interval * dayMs,
            lastReviewDate = System.currentTimeMillis())
        flashcardDao.update(updated)
        awardPoints(5)
        return updated
    }

    // ── Notes ─────────────────────────────────────────────────────
    fun getAllNotes()              = noteDao.getAll()
    fun searchNotes(q: String)    = noteDao.search(q)
    suspend fun getNoteById(id: Long) = noteDao.getById(id)
    suspend fun saveNote(n: Note)  = noteDao.insert(n)
    suspend fun deleteNote(n: Note) = noteDao.delete(n)

    // ── Alarms ────────────────────────────────────────────────────
    fun getAllAlarms()             = alarmDao.getAll()
    suspend fun getEnabledAlarms() = alarmDao.getEnabled()
    suspend fun getAlarmById(id: Long) = alarmDao.getById(id)
    suspend fun insertAlarm(a: Alarm) = alarmDao.insert(a)
    suspend fun updateAlarm(a: Alarm) = alarmDao.update(a)
    suspend fun deleteAlarm(a: Alarm) = alarmDao.delete(a)
    suspend fun setAlarmEnabled(id: Long, e: Boolean) = alarmDao.setEnabled(id, e)

    // ── Stats ─────────────────────────────────────────────────────
    fun getUserStats()            = statsDao.get()
    suspend fun getUserStatsOnce() = statsDao.getOnce() ?: UserStats()

    private suspend fun awardPoints(pts: Int) { ensureStats(); statsDao.addPoints(pts) }

    private suspend fun updateStreak() {
        val s = getUserStatsOnce()
        val today = todayStart()
        val yesterday = today - 86_400_000L
        val streak = when {
            s.lastStudyDate >= today    -> s.currentStreak
            s.lastStudyDate >= yesterday -> s.currentStreak + 1
            else                         -> 1
        }
        statsDao.update(s.copy(currentStreak = streak,
            longestStreak = maxOf(s.longestStreak, streak),
            lastStudyDate = System.currentTimeMillis()))
        if (streak > s.currentStreak) awardPoints(20)
    }

    private suspend fun ensureStats() { if (statsDao.getOnce() == null) statsDao.insert(UserStats()) }

    suspend fun getWeeklyMinutes(): List<Pair<String, Int>> {
        val days = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        cal.add(Calendar.DAY_OF_YEAR, -(if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY))
        return days.mapIndexed { i, day ->
            val s = cal.timeInMillis + i * 86_400_000L
            day to sessionDao.getMinutesRange(s, s + 86_400_000L - 1)
        }
    }

    private fun todayStart() = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
