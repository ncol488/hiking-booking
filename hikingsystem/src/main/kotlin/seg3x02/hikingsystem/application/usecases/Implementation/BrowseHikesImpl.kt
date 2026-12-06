package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.usecases.BrowseHikes
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import java.time.Clock
import java.time.LocalDate

class BrowseHikesImpl(
    private val hikeFacade: HikeFacade,
    private val hikerFacade: HikerFacade,
    private val clock: Clock = Clock.systemDefaultZone(),
) : BrowseHikes {

    override fun browseHikes(request: BrowseHikesDto): List<BrowseHikeResultDto> {
        val hikes = hikeFacade.searchOpenHikes(request, LocalDate.now(clock))
            .sortedBy { it.startDateTime }

        val hikerId = request.hikerId ?: return hikes.map { it.copy(matchesSkillLevel = null) }
        val skillProfile = hikerFacade.getSkillProfile(hikerId)
        return hikes.map { hike ->
            hike.copy(matchesSkillLevel = skillProfile.matches(hike), canSignUp = skillProfile.canSignUpFor(hike))
        }
    }

    // Same rule as SignUpForHike: an active member may join a hike at most one level above their skill level.
    private fun HikerSkillProfileDto.canSignUpFor(hike: BrowseHikeResultDto): Boolean =
        membershipStatus == MembershipStatus.ACTIVE && hike.difficulty.ordinal <= skillLevel.ordinal + 1

    private fun HikerSkillProfileDto.matches(hike: BrowseHikeResultDto): Boolean {
        if (membershipStatus != MembershipStatus.ACTIVE) return false

        return when (skillLevel) {
            SkillLevel.BEGINNER ->
                hike.difficulty == SkillLevel.BEGINNER || hike.difficulty == SkillLevel.INTERMEDIATE

            SkillLevel.INTERMEDIATE ->
                hike.difficulty == SkillLevel.INTERMEDIATE || hike.difficulty == SkillLevel.EXPERT

            SkillLevel.EXPERT -> hike.difficulty == SkillLevel.EXPERT
        }
    }
}
