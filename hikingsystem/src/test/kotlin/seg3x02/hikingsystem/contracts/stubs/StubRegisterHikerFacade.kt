package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import java.time.LocalDateTime
import java.util.UUID

data class RegisteredHikerRecord(
    val id: UUID = UUID.randomUUID(),
    val email: String,
    val name: String = "",
    val status: String = "Active",
    val skillLevel: SkillLevel = SkillLevel.BEGINNER,
    val guardianName: String? = null,
    val hasLiabilityWaiver: Boolean = false
)

class StubRegisterHikerFacade : HikerFacade {

    private val invitationCodes = mutableMapOf<String, Boolean>()
    private val profilesByEmail = mutableMapOf<String, RegisteredHikerRecord>()
    private val profilesById = mutableMapOf<UUID, RegisteredHikerRecord>()
    private val existingEmails = mutableSetOf<String>()


    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID {
        if (emailExists(hikerInfo.email)) {
            throw IllegalArgumentException("Email already in use")
        }

        val id = UUID.randomUUID()
        val record = RegisteredHikerRecord(
            id = id,
            email = hikerInfo.email,
            name = hikerInfo.name,
            status = "Active",
            skillLevel = hikerInfo.skillLevel,
            guardianName = hikerInfo.guardianName,
            hasLiabilityWaiver = hikerInfo.waiverAccepted
        )

        profilesByEmail[hikerInfo.email] = record
        profilesById[id] = record

        if (invitationCodes.containsKey(hikerInfo.invitationCode)) {
            invitationCodes[hikerInfo.invitationCode] = false
        }

        return id
    }

    override fun getSkillProfile(hikerId: HikerId): HikerSkillProfileDto =
        throw UnsupportedOperationException("getSkillProfile is outside this contract")

    override fun getDisplayName(hikerId: HikerId): String =
        throw UnsupportedOperationException("getDisplayName is outside this contract")

    override fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean =
        throw UnsupportedOperationException("updateHiker is outside this contract")

    override fun isOrganizerQualified(organizerId: UUID, startDateTime: LocalDateTime, difficulty: SkillLevel): Boolean =
        throw UnsupportedOperationException("isOrganizerQualified is outside this contract")

    override fun existsHiker(hikerId: UUID): Boolean = profilesById.containsKey(hikerId)

    override fun isMembershipActive(hikerId: UUID): Boolean =
        profilesById[hikerId]?.status.equals("Active", ignoreCase = true)

    override fun getHikerSkill(hikerId: UUID): SkillLevel =
        profilesById[hikerId]?.skillLevel ?: SkillLevel.BEGINNER

    override fun getEmail(hikerId: UUID): String {
        throw UnsupportedOperationException("getEmail is outside this contract")
    }

    // Cucumber Helper Functions

    fun registerInvitationCode(code: String, active: Boolean = true) {
        invitationCodes[code] = active
    }

    fun removeInvitationCode(code: String) {
        invitationCodes.remove(code)
    }

    fun isInvitationCodeValid(code: String): Boolean = invitationCodes[code] == true

    fun isInvitationCodeActive(code: String): Boolean = invitationCodes[code] == true

    fun addExistingHikerEmail(email: String) {
        existingEmails.add(email)
    }

    fun emailExists(email: String): Boolean =
        existingEmails.contains(email) || profilesByEmail.containsKey(email)

    fun findHikerByEmail(email: String): RegisteredHikerRecord? = profilesByEmail[email]

    fun hasLiabilityWaiver(email: String): Boolean = profilesByEmail[email]?.hasLiabilityWaiver == true

    // Update Hiker profile queries (not used by these contracts)
    override fun getProfile(hikerId: UUID): seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto? = null
    override fun findIdByEmail(email: String): UUID? = null
}