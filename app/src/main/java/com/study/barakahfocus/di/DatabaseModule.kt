package com.study.barakahfocus.di

import android.content.Context
import androidx.room.Room
import com.study.barakahfocus.data.db.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "barakah_focus_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideSubjectDao(db: AppDatabase) = db.subjectDao()
    @Provides fun providePomodoroSessionDao(db: AppDatabase) = db.pomodoroSessionDao()
    @Provides fun provideTaskDao(db: AppDatabase) = db.taskDao()
    @Provides fun provideFlashcardDao(db: AppDatabase) = db.flashcardDao()
    @Provides fun provideNoteDao(db: AppDatabase) = db.noteDao()
    @Provides fun provideRoutineDao(db: AppDatabase) = db.routineDao()
    @Provides fun provideCalendarEventDao(db: AppDatabase) = db.calendarEventDao()
    @Provides fun provideUserStatsDao(db: AppDatabase) = db.userStatsDao()
}
