package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.LeaderCertification
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import java.time.LocalDateTime
import java.util.UUID

class StubUpdateHikerFacade : HikerFacade {

    val hikers: MutableMap<UUID, Hiker> = mutableMapOf()
    var lastUpdatedHikerId: UUID? = null
        private set
    var lastUpdatedDto: UpdateHikerDto? = null
        private set

    override fun existsHiker(hikerId: UUID): Boolean =
        hikers.containsKey(hikerId)

    override fun updateHiker(
        hikerId: UUID,
        hikerInfo: UpdateHikerDto
    ): Boolean {
        lastUpdatedHikerId = hikerId
        lastUpdatedDto = hikerInfo

        val existingHiker = hikers[hikerId] ?: return false

        // Update domain entity attributes based on the incoming DTO
        hikers[hikerId] = existingHiker.copy(
            membershipStatus = hikerInfo.membershipStatus ?: existingHiker.membershipStatus,
            organizerLevel = hikerInfo.organizerLevel ?: existingHiker.organizerLevel,
            leaderCertification = if (
                hikerInfo.certificationNumber != null &&
                hikerInfo.certificationIssueDate != null &&
                hikerInfo.certificationExpiryDate != null
            ) {
                LeaderCertification(
                    certificationNumber = hikerInfo.certificationNumber,
                    issueDate = hikerInfo.certificationIssueDate.atStartOfDay(),
                    expiryDate = hikerInfo.certificationExpiryDate.atStartOfDay()
                )
            } else {
                existingHiker.leaderCertification
            }
        )
        return true
    }

    override fun isMembershipActive(hikerId: UUID): Boolean =
        hikers[hikerId]?.membershipStatus == MembershipStatus.ACTIVE

    override fun getHikerSkill(hikerId: UUID): SkillLevel =
        hikers[hikerId]?.profile?.skillLevel ?: SkillLevel.BEGINNER

    override fun getEmail(hikerId: UUID): String =
        throw UnsupportedOperationException("getEmail is outside this contract")

    override fun getDisplayName(hikerId: HikerId): String =
       throw UnsupportedOperationException("getDisplayName is outside this contract")

    override fun getSkillProfile(hikerId: HikerId): HikerSkillProfileDto =
        throw UnsupportedOperationException("getSkillProfile lookup is outside this contract")

    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID =
        throw UnsupportedOperationException("registerHiker is outside this contract")

    override fun isOrganizerQualified(
        organizerId: UUID,
        startDateTime: LocalDateTime,
        difficulty: SkillLevel
    ): Boolean =
        throw UnsupportedOperationException("Organizer qualification is outside this contract")

    // Update Hiker profile queries (not used by these contracts)
    override fun getProfile(hikerId: UUID): seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto? = null
    override fun findIdByEmail(email: String): UUID? = null
}