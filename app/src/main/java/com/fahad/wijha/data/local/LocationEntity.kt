package com.fahad.wijha.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
    val createdAtMillis: Long,
)
