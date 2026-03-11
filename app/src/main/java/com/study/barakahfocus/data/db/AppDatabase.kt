package com.study.barakahfocus.data.db

import androidx.room.*
import com.study.barakahfocus.data.model.*

@Database(
    entities = [Subject::class, PomodoroSession::class, Task::class,
                Flashcard::class, Note::class, Alarm::class, UserStats::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun pomodoroSessionDao(): PomodoroSessionDao
    abstract fun taskDao(): TaskDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun noteDao(): NoteDao
    abstract fun alarmDao(): AlarmDao
    abstract fun userStatsDao(): UserStatsDao
}
