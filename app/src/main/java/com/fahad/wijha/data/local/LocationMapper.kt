package com.fahad.wijha.data.local

import com.fahad.wijha.core.model.SavedLocation

fun LocationEntity.toSavedLocation(): SavedLocation = SavedLocation(
    id = id.takeIf { it != 0L },
    name = name,
    type = type,
    latitude = latitude,
    longitude = longitude,
)

fun SavedLocation.toLocationEntity(createdAtMillis: Long): LocationEntity = LocationEntity(
    id = id ?: 0,
    name = name,
    type = type,
    latitude = latitude,
    longitude = longitude,
    createdAtMillis = createdAtMillis,
)
