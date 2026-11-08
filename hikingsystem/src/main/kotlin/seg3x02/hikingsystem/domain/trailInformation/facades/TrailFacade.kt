package seg3x02.hikingsystem.domain.trailInformation.facades

import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDateTime
import java.util.UUID

interface TrailFacade {
    fun isTrailEligible(trailId: UUID, startDateTime: LocalDateTime): Boolean
    fun getTrailDifficulty(trailId: UUID): SkillLevel?
}