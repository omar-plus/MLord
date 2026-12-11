package com.mlord.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.mlord.data.fake.FakeDataSource
import com.mlord.data.settings.DataStoreSettingsRepository
import com.mlord.data.repository.FakeFeedRepository
import com.mlord.data.repository.InMemoryHistoryRepository
import com.mlord.data.repository.InMemoryMangaRepository
import com.mlord.domain.repository.FeedRepository
import com.mlord.domain.repository.HistoryRepository
import com.mlord.domain.repository.MangaRepository
import com.mlord.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideFakeDataSource(): FakeDataSource = FakeDataSource()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
            produceFile = { context.preferencesDataStoreFile("mlord_settings") },
        )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMangaRepository(implementation: InMemoryMangaRepository): MangaRepository

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(implementation: InMemoryHistoryRepository): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindFeedRepository(implementation: FakeFeedRepository): FeedRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(implementation: DataStoreSettingsRepository): SettingsRepository
}
