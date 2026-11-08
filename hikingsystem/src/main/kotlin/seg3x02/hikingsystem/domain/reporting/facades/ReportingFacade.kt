package seg3x02.hikingsystem.domain.reporting.facades

import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageReport

interface ReportingFacade {
    fun generateTrailUsageReport(query: TrailUsageQuery): TrailUsageReport
}
