package com.fahad.wijha.data.repository

import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.di.ApplicationScope
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Ends guidance in one place. The stop button on the arrow screen and the stop action on the
 * notification must do exactly the same thing, otherwise one of them leaves a stale destination
 * behind: the screen shows nothing while the notification keeps pointing somewhere.
 */
interface GuidanceStopper {
    /** Clears the destination now and forgets the stored id, so nothing returns on next launch. */
    fun stop()
}

@Singleton
class RepositoryGuidanceStopper @Inject constructor(
    private val locationRepository: LocationRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationScope private val scope: CoroutineScope,
) : GuidanceStopper {

    override fun stop() {
        locationRepository.clearTarget()
        scope.launch { settingsRepository.setActiveTargetId(null) }
    }
}
