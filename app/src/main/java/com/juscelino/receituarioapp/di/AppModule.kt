package com.juscelino.receituarioapp.di

import android.content.Context
import androidx.room.Room
import com.juscelino.receituarioapp.data.local.AppDatabase
import com.juscelino.receituarioapp.data.local.dao.MedicamentoDao
import com.juscelino.receituarioapp.data.repository.MedicamentoRepositoryImpl
import com.juscelino.receituarioapp.data.scheduler.AndroidAlarmScheduler
import com.juscelino.receituarioapp.domain.repository.MedicamentoRepository
import com.juscelino.receituarioapp.domain.scheduler.AlarmScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideMedicamentoDao(db: AppDatabase): MedicamentoDao = db.medicamentoDao

    @Provides
    @Singleton
    fun provideMedicamentoRepository(dao: MedicamentoDao): MedicamentoRepository {
        return MedicamentoRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideAlarmScheduler(@ApplicationContext context: Context): AlarmScheduler {
        return AndroidAlarmScheduler(context)
    }
}
