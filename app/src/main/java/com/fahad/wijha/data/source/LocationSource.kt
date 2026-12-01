package com.fahad.wijha.data.source

import com.fahad.wijha.core.model.PositionFix
import kotlinx.coroutines.flow.Flow

interface LocationSource {
    fun positionUpdates(): Flow<PositionFix>
}
