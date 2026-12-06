package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.usecases.BrowseHikes
import seg3x02.hikingsystem.application.usecases.CancelHike
import seg3x02.hikingsystem.application.usecases.CreateHike
import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import kotlin.math.roundToLong


data class CreateHikeRequest(
    val title: String,
    val description: String,
    val trailId: UUID,
    val startDateTime: LocalDateTime,
    val durationHours: Double,
    val registrationDeadline: LocalDateTime,
    val capacity: Int,
)

data class CreatedHikeResponse(val hikeId: UUID)

data class CancelHikeRequest(val reason: String)

@RestController
class HikeController(
    private val browseHikes: BrowseHikes,
    private val createHike: CreateHike,
    private val cancelHike: CancelHike,
) {
    /**
     * Browse Hikes. Public (permitAll in SecurityConfig).
     * The viewer's email and hiker id come from the authenticated user, never from the request,
     */
    @GetMapping("/api/hikes")
    fun browse(
        @RequestParam(required = false) trail: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam(required = false) difficulty: String?,   // BEGINNER | INTERMEDIATE | EXPERT
        @AuthenticationPrincipal user: UserDetailsImpl?,      // null for visitors
    ): List<BrowseHikeResultDto> =
        browseHikes.browseHikes(
            BrowseHikesDto(
                trailName = trail?.takeIf { it.isNotBlank() },
                hikeDate = date,
                difficulty = difficulty?.takeIf { it.isNotBlank() },
                userEmail = user?.username,
                hikerId = user?.hikerId,
            ),
        )

    @PostMapping("/api/hikes")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: CreateHikeRequest,
        @AuthenticationPrincipal user: UserDetailsImpl,
    ): CreatedHikeResponse {
        val organizerId = requireNotNull(user.hikerId) { "Your account has no hiker profile, so it cannot organize hikes." }
        require(request.durationHours > 0) { "The hike duration must be positive." }

        val hikeId = createHike.createHike(
            CreateHikeDto(
                organizerId = organizerId,
                title = request.title,
                description = request.description,
                trailId = request.trailId,
                startDateTime = request.startDateTime,
                duration = Duration.ofMinutes((request.durationHours * 60).roundToLong()),
                registrationDeadline = request.registrationDeadline,
                capacity = request.capacity,
            ),
        )
        return CreatedHikeResponse(hikeId)
    }

    @PostMapping("/api/hikes/{hikeId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cancel(
        @PathVariable hikeId: UUID,
        @RequestBody request: CancelHikeRequest,
        @AuthenticationPrincipal user: UserDetailsImpl,
    ) {
        cancelHike.cancelHike(
            CancelHikeDto(
                hikeId = hikeId,
                cancelledByEmail = user.username,
                cancellationReason = request.reason,
            ),
        )
    }


    @ExceptionHandler(IllegalArgumentException::class, IllegalStateException::class)
    fun handleInvalidHike(ex: RuntimeException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(ex.message ?: "The request could not be completed."))

}