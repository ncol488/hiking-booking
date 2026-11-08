package seg3x02.hikingsystem.domain.reporting.valueobjects

import seg3x02.hikingsystem.domain.trailInformation.entities.TrailId
import java.time.LocalDate

data class TrailUsageReport(
    val trailId: TrailId,
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val totalHikes: Int,
    val totalParticipants: Int,
    val cancelledHikesCount: Int,
) {
    init {
        require(periodStart <= periodEnd) { "The report start date must not be after its end date" }
        require(totalHikes >= 0) { "The total hike count must not be negative" }
        require(totalParticipants >= 0) { "The total participant count must not be negative" }
        require(cancelledHikesCount >= 0) { "The cancelled hike count must not be negative" }
        require(cancelledHikesCount <= totalHikes) {
            "The cancelled hike count must not exceed the total hike count"
        }
    }
}
