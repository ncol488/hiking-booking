package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.usecases.RegisterHiker
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import java.time.LocalDate
import java.time.Period
import java.util.UUID

class RegisterHikerImpl(
    private var hikerFacade: HikerFacade): RegisterHiker {
    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID {

        validatePreconditions(hikerInfo)

        return try {
            hikerFacade.registerHiker(hikerInfo)
        }catch (e: Exception){
            throw IllegalStateException("Hiker registration failed: Facade returned null identifier")
        }
    }
}

private fun validatePreconditions(dto: RegisterHikerDto) {
        if (dto.invitationCode.isNullOrBlank()) {
            throw IllegalArgumentException("Hiker cannot be registered: invitation code must not be blank")
        }
        if (dto.email.isNullOrBlank() || !dto.email.contains("@")) {
            throw IllegalArgumentException("Hiker cannot be registered: a valid email address is required")
        }
        if (!dto.waiverAccepted) {
            throw IllegalArgumentException("Hiker cannot be registered: waiver must be accepted")
        }
        if (Period.between(dto.dateOfBirth, LocalDate.now()).years < 18 &&
            dto.guardianName.isNullOrBlank()
        ) {
            throw IllegalArgumentException("Hiker cannot be registered: guardian name is required for minors")
        }
}