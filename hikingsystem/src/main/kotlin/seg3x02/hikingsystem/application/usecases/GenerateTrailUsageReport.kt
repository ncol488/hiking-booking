package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.TrailUsageReportQueryDto
import seg3x02.hikingsystem.application.dtos.queries.TrailUsageReportResultDto

interface GenerateTrailUsageReport {
    fun generateReport(request: TrailUsageReportQueryDto): TrailUsageReportResultDto
}
