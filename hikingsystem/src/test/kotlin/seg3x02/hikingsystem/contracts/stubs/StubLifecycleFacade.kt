package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class StubCreateHikeTrailFacade : TrailFacade {
    var hikingPermitted = true
    var inOpenSeason = true
    var difficulty: SkillLevel? = SkillLevel.INTERMEDIATE

    override fun isTrailEligible(trailId: UUID, startDateTime: LocalDateTime): Boolean =
        hikingPermitted && inOpenSeason

    override fun getTrailDifficulty(trailId: UUID): SkillLevel? = difficulty

    override fun getTrailName(trailId: UUID): String = "Test Trail"

    override fun getStartingPoint(trailId: UUID): String = "Test Starting Point"
}

class StubCreateHikeHikerFacade : HikerFacade {
    var isOrganizer = true
    var certificationValid = true
    var organizerSkillLevel: SkillLevel = SkillLevel.EXPERT

    override fun isOrganizerQualified(
        organizerId: UUID, startDateTime: LocalDateTime, difficulty: SkillLevel
    ): Boolean = isOrganizer && certificationValid && organizerSkillLevel >= difficulty

    override fun getSkillProfile(hikerId: HikerId): HikerSkillProfileDto =
        throw UnsupportedOperationException("Skill profile is outside this contract")

    override fun getDisplayName(hikerId: HikerId): String =
        throw UnsupportedOperationException("Organizer lookup is outside this contract")

    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID =
        throw UnsupportedOperationException("Register Hiker is outside this contract")

    override fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean =
        throw UnsupportedOperationException("Update Hiker is outside this contract")

    override fun existsHiker(hikerId: UUID): Boolean =
        throw UnsupportedOperationException("Exists Hiker is outside this contract")

    override fun isMembershipActive(hikerId: UUID): Boolean =
        throw UnsupportedOperationException("Membership checks are outside this contract")

    override fun getHikerSkill(hikerId: UUID): SkillLevel =
        throw UnsupportedOperationException("Hiker skill lookup is outside this contract")

    override fun getEmail(hikerId: UUID): String =
        throw UnsupportedOperationException("Hiker email lookup is outside this contract")

    // Update Hiker profile queries (not used by these contracts)
    override fun getProfile(hikerId: UUID): seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto? = null
    override fun findIdByEmail(email: String): UUID? = null
}

// temporary stand-in for HikeFacadeImpl: create and close use the repository and factory stubs
class StubCreateHikeHikeFacade(
    private val hikeRepository: HikeRepositoryStub,
    private val hikeFactory: HikeFactoryStub
) : HikeFacade {

    override fun checkDeadline(deadline: LocalDateTime, startDateTime: LocalDateTime): Boolean =
        deadline.isBefore(startDateTime) && !deadline.isBefore(startDateTime.minusWeeks(2))

    override fun createHike(hikeInfo: CreateHikeDto): UUID {
        val hike = hikeFactory.createHike(hikeInfo)
        hikeRepository.save(hike)
        return hike.id
    }

    override fun closeHike(hikeId: UUID): String? {
        val hike = hikeRepository.find(hikeId) ?: return "Hike not found"
        val open = hike.status == HikeStatus.OPEN || hike.status == HikeStatus.FULL
        if (!open || LocalDateTime.now().isBefore(hike.registrationDeadline)) return "Hike cannot be closed"
        hike.status = HikeStatus.CLOSED
        hikeRepository.save(hike)
        return null
    }

    override fun searchOpenHikes(criteria: BrowseHikesDto, today: LocalDate): List<BrowseHikeResultDto> =
        throw UnsupportedOperationException("Browse is outside this contract")

    override fun cancelHike(cancelInfo: CancelHikeDto): Unit =
        throw UnsupportedOperationException("Cancel Hike is outside this contract")

    override fun getHikeStatus(hikeId: UUID): HikeStatus =
        throw UnsupportedOperationException("Outside this contract")

    override fun isHikeOpenOrFull(hikeId: UUID): Boolean =
        throw UnsupportedOperationException("Outside this contract")

    override fun getHikeDifficulty(hikeId: UUID): SkillLevel =
        throw UnsupportedOperationException("Outside this contract")

    override fun isOneSpotLeft(hikeId: UUID): Boolean =
        throw UnsupportedOperationException("Outside this contract")

    override fun markHikeAsFull(hikeId: UUID): Unit =
        throw UnsupportedOperationException("Outside this contract")

    override fun markHikeAsOpen(hikeId: UUID): Unit =
        throw UnsupportedOperationException("Outside this contract")

    override fun getHike(hikeId: UUID): seg3x02.hikingsystem.domain.hikeManagement.entities.Hike? =
        throw UnsupportedOperationException("Hike lookup is outside this contract")
}