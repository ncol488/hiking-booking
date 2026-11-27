package seg3x02.hikingsystem.domain.reporting.facades.implementation

import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import seg3x02.hikingsystem.domain.reporting.facades.ReportingFacade
import seg3x02.hikingsystem.domain.reporting.services.TrailUsageReportService
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageReport

class ReportingFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val signUpRepository: SignUpRepository,
    private val reportService: TrailUsageReportService = TrailUsageReportService(),
) : ReportingFacade {
    override fun generateTrailUsageReport(query: TrailUsageQuery): TrailUsageReport {
        val hikes = hikeRepository.findByTrailAndStartBetween(
            query.trailId,
            query.startDate.atStartOfDay(),
            query.endDate.plusDays(1).atStartOfDay(),
        )
        val report = TrailUsageReport(
            trailId = query.trailId,
            periodStart = query.startDate,
            periodEnd = query.endDate,
            totalHikes = hikes.size,
            totalParticipants = hikes.sumOf { signUpRepository.countConfirmed(it.id) },
            cancelledHikesCount = hikes.count { it.status == HikeStatus.CANCELLED },
        )
        return reportService.verifyReportMatchesQuery(query, report)
    }
}
