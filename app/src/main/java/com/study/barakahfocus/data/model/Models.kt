package com.study.barakahfocus.data.model

import androidx.room.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// ── Type Converters ──────────────────────────────────────────────
class Converters {
    private val gson = Gson()
    @TypeConverter fun fromStringList(v: String): List<String> =
        gson.fromJson(v, object : TypeToken<List<String>>() {}.type) ?: emptyList()
    @TypeConverter fun toStringList(l: List<String>): String = gson.toJson(l)
}

// ── Entities ─────────────────────────────────────────────────────
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String = "#4CAF50",
    val emoji: String = "📚",
    val dailyGoalMinutes: Int = 60,
    val totalStudyMinutes: Long = 0,
    val sessionCount: Int = 0
)

@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long = 0,
    val subjectName: String = "",
    val durationMinutes: Int,
    val sessionType: String = "FOCUS",
    val completedAt: Long = System.currentTimeMillis(),
    val wasCompleted: Boolean = true
)

@Entity(tableName = "tasks")
@TypeConverters(Converters::class)
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val subjectId: Long = 0,
    val subjectName: String = "",
    val deadline: Long = 0L,
    val priority: Int = 2,
    val estimatedMinutes: Int = 30,
    val isCompleted: Boolean = false,
    val subtasks: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class Flashcard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long = 0,
    val subjectName: String = "",
    val front: String,
    val back: String,
    val imageUri: String = "",
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 1,
    val repetitions: Int = 0,
    val nextReviewDate: Long = System.currentTimeMillis(),
    val lastReviewDate: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
@TypeConverters(Converters::class)
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String = "",
    val subjectId: Long = 0,
    val subjectName: String = "",
    val colorHex: String = "#FFFFFF",
    val tags: List<String> = emptyList(),
    val wordCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alarms")
data class Alarm(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val hour: Int,
    val minute: Int,
    val repeatDays: String = "0000000",
    val isEnabled: Boolean = true,
    val soundResName: String = "alarm_bell",
    val snoozeDurationMinutes: Int = 5,
    val vibrationEnabled: Boolean = true,
    val alarmType: String = "WAKE_UP",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Long = 1,
    val studentName: String = "Student",
    val totalPoints: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStudyDate: Long = 0L,
    val totalSessionsCompleted: Int = 0
)

// ── SRS Rating ───────────────────────────────────────────────────
enum class SrsRating { AGAIN, HARD, GOOD, EASY }

// ── Level System ─────────────────────────────────────────────────
object LevelSystem {
    data class Level(val number: Int, val title: String, val minPoints: Int)
    val levels = listOf(
        Level(1, "🎒 Student",      0),
        Level(2, "📖 Scholar",      500),
        Level(3, "📜 Hafiz",        1500),
        Level(4, "🎓 Sheikh",       3000),
        Level(5, "🌟 Grand Master", 6000)
    )
    fun getLevel(pts: Int) = levels.lastOrNull { pts >= it.minPoints } ?: levels[0]
}

// ── Islamic Quotes ───────────────────────────────────────────────
object IslamicQuotes {
    val list = listOf(
        "Seek knowledge from the cradle to the grave. — Prophet Muhammad ﷺ",
        "The seeking of knowledge is obligatory upon every Muslim.",
        "Read in the name of your Lord who created. — Quran 96:1",
        "Allah will raise those who have believed and those given knowledge. — Quran 58:11",
        "The best of you are those who learn the Quran and teach it.",
        "An hour's reflection is better than a year's worship.",
        "Knowledge is the lost property of the believer.",
        "Whoever follows a path seeking knowledge, Allah eases his path to Paradise."
    )
    fun getForToday(): String {
        val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        return list[day % list.size]
    }
}
