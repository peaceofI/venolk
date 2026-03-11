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
object AppModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "barakah_focus.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun subjectDao(db: AppDatabase)   = db.subjectDao()
    @Provides fun sessionDao(db: AppDatabase)    = db.pomodoroSessionDao()
    @Provides fun taskDao(db: AppDatabase)       = db.taskDao()
    @Provides fun flashcardDao(db: AppDatabase)  = db.flashcardDao()
    @Provides fun noteDao(db: AppDatabase)       = db.noteDao()
    @Provides fun alarmDao(db: AppDatabase)      = db.alarmDao()
    @Provides fun statsDao(db: AppDatabase)      = db.userStatsDao()
}
