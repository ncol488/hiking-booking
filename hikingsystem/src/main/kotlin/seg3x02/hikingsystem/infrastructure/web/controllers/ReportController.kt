package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import seg3x02.hikingsystem.application.dtos.queries.TrailUsageReportQueryDto
import seg3x02.hikingsystem.application.dtos.queries.TrailUsageReportResultDto
import seg3x02.hikingsystem.application.usecases.GenerateTrailUsageReport
import java.time.LocalDate
import java.util.UUID

@RestController
class ReportController(private val generateTrailUsageReport: GenerateTrailUsageReport) {
    @GetMapping("/api/reports/trail-usage")
    fun trailUsage(
        @RequestParam trailId: UUID,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate,
    ): TrailUsageReportResultDto =
        generateTrailUsageReport.generateReport(
            TrailUsageReportQueryDto(
                trailId = trailId,
                startDate = startDate,
                endDate = endDate,
            ),
        )
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInvalidReport(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(ex.message ?: "Invalid report request."))

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleBadParameter(ex: MethodArgumentTypeMismatchException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse("Invalid value for '${ex.name}'."))

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingParameter(ex: MissingServletRequestParameterException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse("Missing required parameter '${ex.parameterName}'."))

}