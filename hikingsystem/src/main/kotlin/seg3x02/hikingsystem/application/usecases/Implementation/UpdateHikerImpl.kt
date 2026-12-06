package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.usecases.UpdateHiker
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import java.util.UUID

class UpdateHikerImpl(
    private var hikerFacade: HikerFacade): UpdateHiker {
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