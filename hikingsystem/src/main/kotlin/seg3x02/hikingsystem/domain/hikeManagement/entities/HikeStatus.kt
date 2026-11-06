package seg3x02.hikingsystem.domain.hikeManagement.entities

 enum class HikeStatus {
    OPEN, FULL, CLOSED, CANCELLED;

    fun acceptsSignUps(): Boolean = this == OPEN || this == FULL
    fun canBeClosed(): Boolean = this == OPEN || this == FULL
    fun canBeCancelled(): Boolean = this != CANCELLED && this != CLOSED
}
