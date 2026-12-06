package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class StubHikeFacade : HikeFacade {

    var hikes: List<BrowseHikeResultDto> = emptyList()
    var searchDate: LocalDate? = null
    var hike: Hike? = null

    override fun searchOpenHikes(
        criteria: BrowseHikesDto,
        today: LocalDate
    ): List<BrowseHikeResultDto> {
        searchDate = today
        return hikes
    }

    override fun createHike(hikeInfo: CreateHikeDto): UUID =
        throw UnsupportedOperationException("Create Hike is outside this contract")

    override fun closeHike(hikeId: UUID): String? =
        throw UnsupportedOperationException("Close Hike is outside this contract")

    override fun cancelHike(cancelInfo: CancelHikeDto) =
        throw UnsupportedOperationException("Cancel Hike is outside this contract")

    override fun checkDeadline(
        deadline: LocalDateTime,
        startDateTime: LocalDateTime
    ): Boolean =
        throw UnsupportedOperationException("Deadline checks are outside this contract")

    override fun getHikeStatus(hikeId: UUID): HikeStatus =
        throw UnsupportedOperationException("Hike status is outside this contract")

    override fun isHikeOpenOrFull(hikeId: UUID): Boolean =
        throw UnsupportedOperationException("Hike status is outside this contract")

    override fun getHikeDifficulty(hikeId: UUID): SkillLevel =
        throw UnsupportedOperationException("Hike difficulty is outside this contract")

    override fun isOneSpotLeft(hikeId: UUID): Boolean =
        throw UnsupportedOperationException("Capacity checks are outside this contract")

    override fun markHikeAsFull(hikeId: UUID) =
        throw UnsupportedOperationException("Marking hike full is outside this contract")

    override fun markHikeAsOpen(hikeId: UUID) =
        throw UnsupportedOperationException("Marking hike open is outside this contract")

    override fun getHike(hikeId: UUID): Hike? =
        hike
}

class StubHikerFacade : HikerFacade {

    var profile = HikerSkillProfileDto(
        skillLevel = SkillLevel.BEGINNER,
        membershipStatus =
            seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus.ACTIVE,
    )

    var skillProfileRequests = 0
        private set

    var requestedHikerId: HikerId? = null
        private set

    var emails = mutableMapOf<UUID, String>()

    override fun getSkillProfile(hikerId: HikerId): HikerSkillProfileDto {
        skillProfileRequests++
        requestedHikerId = hikerId
        return profile
    }

    override fun getDisplayName(hikerId: HikerId): String =
        throw UnsupportedOperationException(
            "Organizer lookup is outside this application contract"
        )

    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID =
        throw UnsupportedOperationException(
            "Register Hiker is outside this contract"
        )

    override fun updateHiker(
        hikerId: UUID,
        hikerInfo: UpdateHikerDto
    ): Boolean =
        throw UnsupportedOperationException(
            "Update Hiker is outside this contract"
        )

    override fun isOrganizerQualified(
        organizerId: UUID,
        startDateTime: LocalDateTime,
        difficulty: SkillLevel,
    ): Boolean =
        throw UnsupportedOperationException(
            "Organizer qualification is outside this contract"
        )

    override fun existsHiker(hikerId: UUID): Boolean =
        throw UnsupportedOperationException(
            "Hiker existence checks are outside this contract"
        )

    override fun isMembershipActive(hikerId: UUID): Boolean =
        throw UnsupportedOperationException(
            "Membership checks are outside this contract"
        )

    override fun getHikerSkill(hikerId: UUID): SkillLevel =
        throw UnsupportedOperationException(
            "Hiker skill lookup is outside this contract"
        )

    override fun getEmail(hikerId: UUID): String =
        emails[hikerId]
            ?: throw IllegalArgumentException("No email found for hiker")

    // Update Hiker profile queries (not used by these contracts)
    override fun getProfile(hikerId: UUID): seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto? = null
    override fun findIdByEmail(email: String): UUID? = null
}
