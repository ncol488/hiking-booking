package seg3x02.hikingsystem.domain.hikeManagement.entities


import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDateTime
import java.util.*

class Hike(
    val id: UUID,
    val title: String,
    val description: String,
    val trail: UUID,
    val organizer: UUID,
    private val startDateTime: LocalDateTime,
    val duration: Duration,
    val capacity: Int,
    val deadline: LocalDateTime,
    var status: HikeStatus
) {
    val participants: MutableList<UUID> = ArrayList()
    val waitlisted: MutableList<UUID> = ArrayList()
}
/*
  fun close(): UUID? {
        status = HikeStatus.CLOSED
    }
    
     fun closeTime(): LocalDateTime {
        return startDateTime.plus(duration)
    }

 */