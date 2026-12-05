package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.TrailUsageReportQueryDto
import seg3x02.hikingsystem.application.dtos.queries.TrailUsageReportResultDto
import seg3x02.hikingsystem.application.usecases.GenerateTrailUsageReport
import seg3x02.hikingsystem.domain.reporting.facades.ReportingFacade
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery

class GenerateTrailUsageReportImpl(private val reportingFacade: ReportingFacade, ): GenerateTrailUsageReport {
    override fun generateReport(request: TrailUsageReportQueryDto): TrailUsageReportResultDto {
        val query = TrailUsageQuery(
            trailId = request.trailId,
            startDate = request.startDate,
            endDate = request.endDate,
        )
        val report = reportingFacade.generateTrailUsageReport(query)
        return TrailUsageReportResultDto(
            trailId = report.trailId,
            periodStart = report.periodStart,
            periodEnd = report.periodEnd,
            totalHikes = report.totalHikes,
            totalParticipants = report.totalParticipants,
            cancelledHikesCount = report.cancelledHikesCount,
        )
    }
}
