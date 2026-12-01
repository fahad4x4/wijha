package com.fahad.wijha.data.repository

import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.local.LocationDao
import com.fahad.wijha.data.local.toLocationEntity
import com.fahad.wijha.data.local.toSavedLocation
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

@Singleton
class RoomLocationRepository @Inject constructor(
    private val locationDao: LocationDao,
) : LocationRepository {

    private val selected = MutableStateFlow<SavedLocation?>(null)

    override val selectedTarget: StateFlow<SavedLocation?> = selected.asStateFlow()

    override fun selectTarget(location: SavedLocation) {
        selected.value = location
    }

    override fun clearTarget() {
        selected.value = null
    }

    override fun observeLocations(): Flow<List<SavedLocation>> =
        locationDao.getAll().map { entities -> entities.map { it.toSavedLocation() } }

    override suspend fun getLocation(id: Long): SavedLocation? =
        locationDao.getById(id)?.toSavedLocation()

    override suspend fun addLocation(location: SavedLocation): Long =
        locationDao.insert(location.toLocationEntity(createdAtMillis = System.currentTimeMillis()))

    override suspend fun addLocations(locations: List<SavedLocation>): List<Long> {
        val createdAtMillis = System.currentTimeMillis()
        return locationDao.insertAll(locations.map { it.toLocationEntity(createdAtMillis) })
    }

    override suspend fun updateLocation(location: SavedLocation) {
        val id = requireNotNull(location.id) { "A stored location needs an id" }
        val stored = locationDao.getById(id) ?: return
        locationDao.update(location.toLocationEntity(createdAtMillis = stored.createdAtMillis))
    }

    override suspend fun deleteLocation(id: Long) {
        locationDao.deleteById(id)
    }

    override suspend fun deleteAllLocations() {
        locationDao.deleteAll()
    }
}
