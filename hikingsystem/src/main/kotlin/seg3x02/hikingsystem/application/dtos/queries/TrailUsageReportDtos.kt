package seg3x02.hikingsystem.application.dtos.queries

import java.time.LocalDate
import java.util.UUID

data class TrailUsageReportQueryDto(
    val trailId: UUID,
    val startDate: LocalDate,
    val endDate: LocalDate,
)

data class TrailUsageReportResultDto(
    val trailId: UUID,
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val totalHikes: Int,
    val totalParticipants: Int,
    val cancelledHikesCount: Int,
)