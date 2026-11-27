package seg3x02.hikingsystem.domain.hikeManagement.entities

import java.time.Duration
import java.time.LocalDateTime
import java.util.*

class Hike(
    val id: UUID,
    val title: String,
    val description: String,
    val trail: UUID,
    val organizer: UUID,
    val startDateTime: LocalDateTime,
    val duration: Duration,
    val capacity: Int,
    val registrationDeadline: LocalDateTime,
    var status: HikeStatus
) {
    val participants: MutableList<UUID> = ArrayList()
    val waitlisted: MutableList<UUID> = ArrayList()

    fun acceptsRegistrations(): Boolean = status == HikeStatus.OPEN || status == HikeStatus.FULL

    fun hasStarted(now: LocalDateTime): Boolean = !now.isBefore(startDateTime)

    fun isDeadlineReached(now: LocalDateTime): Boolean = !now.isBefore(registrationDeadline)

    fun close(now: LocalDateTime) {
        check(acceptsRegistrations()) { "Only an open or full hike can be closed (status is $status)" }
        check(isDeadlineReached(now)) { "The registration deadline of the hike has not been reached" }
        status = HikeStatus.CLOSED
    }

    fun cancel(now: LocalDateTime) {
        check(status != HikeStatus.CANCELLED) { "The hike is already cancelled" }
        check(!hasStarted(now)) { "A hike cannot be cancelled after it has started" }
        status = HikeStatus.CANCELLED
    }

    fun markFull() {
        check(status == HikeStatus.OPEN) { "Only an open hike can become full (status is $status)" }
        status = HikeStatus.FULL
    }

    fun markOpen() {
        check(status == HikeStatus.FULL) { "Only a full hike can reopen (status is $status)" }
        status = HikeStatus.OPEN
    }
}
