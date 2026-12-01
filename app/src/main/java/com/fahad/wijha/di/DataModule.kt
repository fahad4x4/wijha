package com.fahad.wijha.di

import android.content.Context
import androidx.room.Room
import com.fahad.wijha.data.document.DocumentStore
import com.fahad.wijha.data.document.SafDocumentStore
import com.fahad.wijha.data.local.LocationDao
import com.fahad.wijha.data.local.WijhaDatabase
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.repository.RoomLocationRepository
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

private const val DATABASE_NAME = "wijha.db"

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

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): WijhaDatabase =
            Room.databaseBuilder(context, WijhaDatabase::class.java, DATABASE_NAME).build()

        @Provides
        fun provideLocationDao(database: WijhaDatabase): LocationDao = database.locationDao()
    }
}
