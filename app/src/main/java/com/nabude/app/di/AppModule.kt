package com.nabude.app.di

import android.content.Context
import androidx.room.Room
import com.nabude.app.core.database.GameProfileDao
import com.nabude.app.core.database.NaBudeDatabase
import com.nabude.app.core.database.PresetDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Навмисно без fallbackToDestructiveMigration: дані користувача не видаляються при оновленні.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NaBudeDatabase =
        Room.databaseBuilder(context, NaBudeDatabase::class.java, "nabude.db").build()

    @Provides fun provideGameProfileDao(db: NaBudeDatabase): GameProfileDao = db.gameProfileDao()

    @Provides fun providePresetDao(db: NaBudeDatabase): PresetDao = db.presetDao()
}
