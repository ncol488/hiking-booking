package seg3x02.hikingsystem.domain.trailInformation.entities

import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDateTime

data class Trail(
    val id: TrailId,
    val name: String,
    val difficulty: SkillLevel,
    val hikingPermitted: Boolean,
    val openSeasonStart: LocalDateTime?,
    val openSeasonEnd: LocalDateTime?,
    val startingPoint: String? = null,
) {
    fun isEligible(startDateTime: LocalDateTime): Boolean {
        if (!hikingPermitted) {
            return false
        }

        if (openSeasonStart != null && startDateTime.isBefore(openSeasonStart)) {
            return false
        }

        if (openSeasonEnd != null && startDateTime.isAfter(openSeasonEnd)) {
            return false
        }

        return true
    }
}
