package seg3x02.hikingsystem.domain.reporting.valueobjects

import seg3x02.hikingsystem.domain.trailInformation.entities.TrailId
import java.time.LocalDate

data class TrailUsageQuery(
    val trailId: TrailId,
    val startDate: LocalDate,
    val endDate: LocalDate,
) {
    init {
        require(startDate <= endDate) { "The query start date must not be after its end date" }
    }
}
