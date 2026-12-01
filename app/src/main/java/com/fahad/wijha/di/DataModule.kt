package com.fahad.wijha.di

import com.fahad.wijha.data.repository.InMemoryLocationRepository
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.data.source.FusedLocationSource
import com.fahad.wijha.data.source.LocationSource
import com.fahad.wijha.data.source.RotationVectorCompassSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindLocationSource(implementation: FusedLocationSource): LocationSource

    @Binds
    abstract fun bindCompassSource(implementation: RotationVectorCompassSource): CompassSource

    @Binds
    abstract fun bindLocationRepository(implementation: InMemoryLocationRepository): LocationRepository
}
