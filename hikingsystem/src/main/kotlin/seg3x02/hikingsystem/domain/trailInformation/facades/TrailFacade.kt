package seg3x02.hikingsystem.domain.trailInformation.facades

import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.trailInformation.entities.TrailId
import java.time.LocalDateTime

interface TrailFacade {
    fun isTrailEligible(
        trailId: TrailId,
        startDateTime: LocalDateTime
    ): Boolean

    fun getTrailDifficulty(
        trailId: TrailId
    ): SkillLevel?

    fun getTrailName(
        trailId: TrailId
    ): String

    fun getStartingPoint(
        trailId: TrailId
    ): String
}
