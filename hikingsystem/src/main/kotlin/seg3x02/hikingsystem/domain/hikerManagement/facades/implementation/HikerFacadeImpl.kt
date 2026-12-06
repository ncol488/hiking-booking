package seg3x02.hikingsystem.domain.hikerManagement.facades.implementation

import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.domain.authentication.facades.AuthenticationFacade
import seg3x02.hikingsystem.domain.hikerManagement.common.EventEmitter
import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.LeaderCertification
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.events.HikerProfileUpdated
import seg3x02.hikingsystem.domain.hikerManagement.events.HikerRegistered
import seg3x02.hikingsystem.domain.hikerManagement.events.LeaderCertified
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.hikerManagement.factories.HikerFactory
import seg3x02.hikingsystem.domain.hikerManagement.repositories.HikerRepository
import seg3x02.hikingsystem.domain.hikerManagement.repositories.InvitationCodeRepository
import seg3x02.hikingsystem.domain.hikerManagement.services.toProfileAddress
import seg3x02.hikingsystem.domain.hikerManagement.services.toAddressDto
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Period
import java.util.Date
import java.util.UUID

class HikerFacadeImpl(
    private val hikerRepository: HikerRepository,
    private val hikerFactory: HikerFactory,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val authenticationFacade: AuthenticationFacade,
    private val eventEmitter: EventEmitter,
    private val clock: Clock,
) : HikerFacade {
    override fun getSkillProfile(hikerId: HikerId): HikerSkillProfileDto {
        val hiker = requireHiker(hikerId)
        return HikerSkillProfileDto(hiker.profile.skillLevel, hiker.membershipStatus)
    }

    override fun getDisplayName(hikerId: HikerId): String = requireHiker(hikerId).profile.name

    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID {
        val code = invitationCodeRepository.findByCode(hikerInfo.invitationCode)
            ?: throw IllegalArgumentException("Invalid invitation code")
        require(code.isUsable()) { "Inactive invitation code" }

        val email = hikerInfo.email.trim().lowercase()
        require(hikerRepository.findByEmail(email) == null && authenticationFacade.getAccountByEmail(email) == null) {
            "Email already in use"
        }
        require(hikerInfo.waiverAccepted) { "The liability waiver must be accepted" }
        val isMinor = Period.between(hikerInfo.dateOfBirth, LocalDate.now(clock)).years < 18
        require(!isMinor || !hikerInfo.guardianName.isNullOrBlank()) {
            "A guardian name is required for hikers under 18"
        }

        val hiker = hikerFactory.createHiker(hikerInfo)
        hikerRepository.save(hiker)

        code.redeem(hiker.id, LocalDateTime.now(clock))
        invitationCodeRepository.save(code)

        eventEmitter.emit(
            HikerRegistered(UUID.randomUUID(), now(), hiker.id, hiker.id, hiker.email, hiker.profile.name),
        )
        return hiker.id
    }

    override fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean {
        val hiker = hikerRepository.findById(hikerId) ?: return false
        val profile = hiker.profile

        hikerInfo.name?.takeIf { it.isNotBlank() }?.let { profile.name = it.trim() }
        hikerInfo.phone?.takeIf { it.isNotBlank() }?.let { profile.phoneNumber = it.trim() }
        hikerInfo.address?.let { profile.address = it.toProfileAddress() }
        hikerInfo.emergencyContact?.let {
            profile.emergencyContactName = it.name
            profile.emergencyContactNumber = it.phone
        }
        hikerInfo.skillLevel?.let { profile.skillLevel = it }
        hikerInfo.membershipStatus?.let { hiker.membershipStatus = it }
       hikerInfo.organizerLevel?.let { hiker.organizerLevel = it }  
       
        val newCertification = certificationFrom(hikerInfo)
        if (newCertification != null) hiker.leaderCertification = newCertification

        hikerRepository.save(hiker)

        eventEmitter.emit(
            HikerProfileUpdated(UUID.randomUUID(), now(), hikerId, hikerId, profile.name, profile.phoneNumber),
        )
        if (newCertification != null) {
            eventEmitter.emit(
                LeaderCertified(UUID.randomUUID(), now(), hikerId, hikerId, newCertification.certificationNumber, ""),
            )
        }
        return true
    }

    override fun isOrganizerQualified(
        organizerId: UUID,
        startDateTime: LocalDateTime,
        difficulty: SkillLevel
    ): Boolean {
        val organizer = hikerRepository.findById(organizerId) ?: return false
        val certification = organizer.leaderCertification ?: return false
        return organizer.membershipStatus == MembershipStatus.ACTIVE &&
                organizer.organizerLevel == OrganizerLevel.ORGANIZER &&
                certification.isValidAt(startDateTime) &&
                organizer.profile.skillLevel >= difficulty
    }

    override fun existsHiker(hikerId: UUID): Boolean = hikerRepository.findById(hikerId) != null
    override fun findIdByEmail(email: String): UUID? = hikerRepository.findByEmail(email.trim().lowercase())?.id

    override fun isMembershipActive(hikerId: UUID): Boolean =
        hikerRepository.findById(hikerId)?.membershipStatus == MembershipStatus.ACTIVE

    override fun getHikerSkill(hikerId: UUID): SkillLevel = requireHiker(hikerId).profile.skillLevel

    override fun getEmail(hikerId: UUID): String = requireHiker(hikerId).email

    private fun requireHiker(hikerId: UUID): Hiker =
        hikerRepository.findById(hikerId) ?: throw IllegalArgumentException("Hiker $hikerId not found")
        

    private fun certificationFrom(dto: UpdateHikerDto): LeaderCertification? {
        val number = dto.certificationNumber?.takeIf { it.isNotBlank() } ?: return null
        val issued = dto.certificationIssueDate ?: return null
        val expires = dto.certificationExpiryDate ?: return null
        return LeaderCertification(number, issued.atStartOfDay(), expires.atTime(LocalTime.MAX))
    }
override fun getProfile(hikerId: UUID): UpdateHikerDto? {
    val hiker = hikerRepository.findById(hikerId) ?: return null
    val p = hiker.profile
    val cert = hiker.leaderCertification
    return UpdateHikerDto(
        email = hiker.email,
        name = p.name,
        phone = p.phoneNumber,
        address = p.address.toAddressDto(),
        emergencyContact = EmergencyContactDto(p.emergencyContactName, p.emergencyContactNumber),
        skillLevel = p.skillLevel,
        membershipStatus = hiker.membershipStatus,
        certificationNumber = cert?.certificationNumber,
        certificationIssueDate = cert?.issueDate?.toLocalDate(),
        certificationExpiryDate = cert?.expiryDate?.toLocalDate(),
        organizerLevel = hiker.organizerLevel,
    )
}
    private fun now(): Date = Date.from(clock.instant())
}
