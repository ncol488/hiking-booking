package seg3x02.hikingsystem.infrastructure.services

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.usecases.RegisterHiker
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import java.util.UUID

@Service
class HikerRegistrationService (
    private val registerHiker: RegisterHiker,
    private val accountRegistrationService: AccountRegistrationService,
    ) {
        @Transactional
        fun register(dto: RegisterHikerDto, password: String): UUID {
            require(password.length >= 8) {
                "Password must have at least 8 characters"
            }
            val hikerId = registerHiker.registerHiker(dto)
            accountRegistrationService.registerAccount(dto.email, password, hikerId, setOf(UserRole.HIKER))
            return hikerId
        }

}