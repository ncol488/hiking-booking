package seg3x02.hikingsystem.domain.notification.entities

 enum class SignUpStatus {
    CONFIRMED, WAITLISTED, CANCELLED;

    fun isConfirmed(): Boolean = this == CONFIRMED
    fun isWaitlisted(): Boolean = this == WAITLISTED
    fun isCancelled(): Boolean = this == CANCELLED
    fun canBeCancelled(): Boolean = this == CONFIRMED || this == WAITLISTED

}
