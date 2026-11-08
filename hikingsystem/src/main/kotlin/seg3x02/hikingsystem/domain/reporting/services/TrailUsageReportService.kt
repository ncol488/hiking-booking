package seg3x02.hikingsystem.domain.reporting.services

import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageReport

class TrailUsageReportService {
    fun verifyReportMatchesQuery(
        query: TrailUsageQuery,
        report: TrailUsageReport,
    ): TrailUsageReport {
        require(report.trailId == query.trailId) { "The report trail must match the query trail" }
        require(report.periodStart == query.startDate) { "The report start date must match the query" }
        require(report.periodEnd == query.endDate) { "The report end date must match the query" }
        return report
    }
}
