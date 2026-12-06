package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.usecases.UpdateHiker
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.authentication.facades.AuthenticationFacade
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import java.util.UUID
import java.time.LocalDate
import java.time.Clock

class UpdateHikerImpl(
    private var hikerFacade: HikerFacade,
    private val authenticationFacade: AuthenticationFacade,
    private val clock: Clock = Clock.systemDefaultZone(),
    ): UpdateHiker {
    override fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean {
        validatePreconditions(hikerInfo)

        if (!hikerFacade.existsHiker(hikerId)) {
            throw IllegalArgumentException("Hiker not found with ID: $hikerId")
        }
        return try {
            hikerFacade.updateHiker(hikerId,hikerInfo)
        }catch (e: Exception){
            throw IllegalStateException("Hiker update failed: ${e.message}", e)
        }
    }
    override fun getProfile(hikerId: UUID): UpdateHikerDto =
    hikerFacade.getProfile(hikerId) ?: throw IllegalArgumentException("Hiker not found with ID: $hikerId")
    
    override fun findHikerIdByEmail(email: String): UUID =
        hikerFacade.findIdByEmail(email) ?: throw IllegalArgumentException("No hiker with email $email")
        
    override fun updateHikerAsAdmin(hikerId: UUID, adminInfo: UpdateHikerDto): UpdateHikerDto {
        val current = getProfile(hikerId)

        val certFields = listOf(adminInfo.certificationNumber, adminInfo.certificationIssueDate, adminInfo.certificationExpiryDate)
        require(certFields.all { it == null } || certFields.none { it == null || (it is String && it.isBlank()) }) {
            "Enter the certification number, issue date and expiry date together"
        }

        // An organizer must hold a valid leader certification
        val newLevel = adminInfo.organizerLevel ?: current.organizerLevel
        if (newLevel == OrganizerLevel.ORGANIZER) {
            val number = adminInfo.certificationNumber ?: current.certificationNumber
            val expiry = adminInfo.certificationExpiryDate ?: current.certificationExpiryDate
            require(!number.isNullOrBlank() && expiry != null) {
                "An organizer needs a leader certification: enter its number, issue date and expiry date"
            }
            require(expiry.isAfter(LocalDate.now(clock))) { "The leader certification has expired" }
        }

        
        val adminChanges = UpdateHikerDto(
            email = current.email,
            membershipStatus = adminInfo.membershipStatus,
            certificationNumber = adminInfo.certificationNumber,
            certificationIssueDate = adminInfo.certificationIssueDate,
            certificationExpiryDate = adminInfo.certificationExpiryDate,
            organizerLevel = adminInfo.organizerLevel,
        )
        updateHiker(hikerId, adminChanges)

        // Keep the login role in step with the organizer level.
        if (newLevel == OrganizerLevel.ORGANIZER) {
            authenticationFacade.grantRole(current.email, UserRole.HIKING_ORGANIZER)
        } else {
            authenticationFacade.revokeRole(current.email, UserRole.HIKING_ORGANIZER)
        }
        return getProfile(hikerId)
    }
}
        

private fun validatePreconditions(dto: UpdateHikerDto) {

    if (dto.email.isBlank() || !dto.email.contains("@")) {
        throw IllegalArgumentException("Hiker cannot be updated: a valid email address is required")
    }

    if (dto.certificationIssueDate != null && dto.certificationExpiryDate != null) {
        if (!dto.certificationIssueDate.isBefore(dto.certificationExpiryDate)) {
            throw IllegalArgumentException("Hiker cannot be updated: certification issue date must be before expiry date")
        }
        
    }
    
   
}