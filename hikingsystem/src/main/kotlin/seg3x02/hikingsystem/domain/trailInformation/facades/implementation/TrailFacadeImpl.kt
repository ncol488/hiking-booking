package seg3x02.hikingsystem.domain.trailInformation.facades.implementation

import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.domain.trailInformation.entities.TrailId
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import seg3x02.hikingsystem.domain.trailInformation.repositories.TrailRepository
import java.time.LocalDateTime

class TrailFacadeImpl(
    private val trailRepository: TrailRepository,
) : TrailFacade {
    override fun isTrailEligible(trailId: TrailId, startDateTime: LocalDateTime): Boolean =
        trailRepository.find(trailId)?.isEligible(startDateTime) ?: false

    override fun getTrailDifficulty(trailId: TrailId): SkillLevel? =
        trailRepository.find(trailId)?.difficulty

    override fun getTrailName(trailId: TrailId): String =
        requireTrail(trailId).name

    override fun getStartingPoint(trailId: TrailId): String {
        val trail = requireTrail(trailId)
        return trail.startingPoint?.takeIf { it.isNotBlank() } ?: trail.name
    }

    private fun requireTrail(trailId: TrailId): Trail =
        trailRepository.find(trailId) ?: throw IllegalArgumentException("Trail $trailId not found")
}
