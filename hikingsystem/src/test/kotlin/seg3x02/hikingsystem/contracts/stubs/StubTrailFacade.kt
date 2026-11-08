package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.trailInformation.entities.TrailId
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import java.time.LocalDateTime

class StubTrailFacade : TrailFacade {

    var trailName: String = "Sample Trail"
    var startingPoint: String = "Sample Starting Point"
    var difficulty: SkillLevel = SkillLevel.BEGINNER
    var eligible: Boolean = true

    override fun isTrailEligible(
        trailId: TrailId,
        startDateTime: LocalDateTime
    ): Boolean = eligible

    override fun getTrailDifficulty(
        trailId: TrailId
    ): SkillLevel = difficulty

    override fun getTrailName(
        trailId: TrailId
    ): String = trailName

    override fun getStartingPoint(
        trailId: TrailId
    ): String = startingPoint
}
