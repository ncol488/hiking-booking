package seg3x02.hikingsystem.application.dtos.queries

import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class BrowseHikesDto(
    val trailName: String? = null,
    val hikeDate: LocalDate? = null,
    val difficulty: String? = null,
    val userEmail: String? = null,
    val hikerId: HikerId? = null,
)

data class BrowseHikeResultDto(
    val hikeId: UUID,
    val title: String,
    val description: String,
    val trailName: String,
    val startDateTime: LocalDateTime,
    val duration: Duration,
    val registrationDeadline: LocalDateTime,
    val difficulty: SkillLevel,
    val organizerName: String,
    val remainingSpots: Int,
    val matchesSkillLevel: Boolean? = null,   // highlight: hike is at the hiker's level or one above (null for visitors)
    val canSignUp: Boolean? = null,           // Sign Up rule: active member and hike at most one level above (null for visitors)
)
