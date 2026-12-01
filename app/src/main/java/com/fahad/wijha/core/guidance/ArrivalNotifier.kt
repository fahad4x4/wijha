package com.fahad.wijha.core.guidance

/**
 * Decides when the arrival notification is due: once per target, the first time it is reached.
 * The flag is re-armed when the target changes or when the state leaves arrival.
 */
class ArrivalNotifier {

    private var targetId: Long? = null
    private var notified = false

    fun shouldNotify(targetId: Long?, arrived: Boolean): Boolean {
        if (targetId == null) {
            reset()
            return false
        }
        if (targetId != this.targetId) {
            this.targetId = targetId
            notified = false
        }
        if (!arrived) {
            notified = false
            return false
        }
        if (notified) return false
        notified = true
        return true
    }

    fun reset() {
        targetId = null
        notified = false
    }
}
