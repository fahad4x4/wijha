package com.fahad.wijha.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.fahad.wijha.data.document.DocumentStore
import com.fahad.wijha.data.document.SafDocumentStore
import com.fahad.wijha.data.appinfo.AppInfoReader
import com.fahad.wijha.data.appinfo.PackageManagerAppInfoReader
import com.fahad.wijha.data.battery.BatteryOptimizationReader
import com.fahad.wijha.service.GuidanceServiceController
import com.fahad.wijha.service.GuidanceServiceStarter
import com.fahad.wijha.data.battery.PowerManagerBatteryOptimizationReader
import com.fahad.wijha.data.local.LocationDao
import com.fahad.wijha.data.permissions.PermissionChecker
import com.fahad.wijha.data.permissions.PermissionReader
import com.fahad.wijha.data.local.WijhaDatabase
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.repository.RepositoryGuidanceStopper
import com.fahad.wijha.data.repository.RoomLocationRepository
import com.fahad.wijha.data.repository.GuidanceStopper
import com.fahad.wijha.data.settings.DataStoreSettingsRepository
import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.data.source.FusedLocationSource
import com.fahad.wijha.data.source.LocationSource
import com.fahad.wijha.data.source.RotationVectorCompassSource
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

private const val DATABASE_NAME = "wijha.db"
private const val SETTINGS_NAME = "wijha_settings"

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_NAME,
)

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindLocationSource(implementation: FusedLocationSource): LocationSource

    @Binds
    abstract fun bindCompassSource(implementation: RotationVectorCompassSource): CompassSource

    @Binds
    abstract fun bindLocationRepository(implementation: RoomLocationRepository): LocationRepository

    @Binds
    abstract fun bindDocumentStore(implementation: SafDocumentStore): DocumentStore

    @Binds
    abstract fun bindSettingsRepository(implementation: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindPermissionReader(implementation: PermissionChecker): PermissionReader

    @Binds
    abstract fun bindBatteryOptimizationReader(
        implementation: PowerManagerBatteryOptimizationReader,
    ): BatteryOptimizationReader

    @Binds
    abstract fun bindAppInfoReader(implementation: PackageManagerAppInfoReader): AppInfoReader

    @Binds
    abstract fun bindGuidanceServiceStarter(
        implementation: GuidanceServiceController,
    ): GuidanceServiceStarter

    @Binds
    abstract fun bindGuidanceStopper(
        implementation: RepositoryGuidanceStopper,
    ): GuidanceStopper

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): WijhaDatabase =
            Room.databaseBuilder(context, WijhaDatabase::class.java, DATABASE_NAME).build()

        @Provides
        fun provideLocationDao(database: WijhaDatabase): LocationDao = database.locationDao()

        @Provides
        @Singleton
        fun provideSettingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.settingsDataStore

        @Provides
        @Singleton
        @ApplicationScope
        fun provideApplicationScope(): CoroutineScope =
            CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}
