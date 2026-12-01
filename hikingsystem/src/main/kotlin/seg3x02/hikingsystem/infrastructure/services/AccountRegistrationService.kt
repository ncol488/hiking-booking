package seg3x02.hikingsystem.infrastructure.services

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import java.util.UUID

@Service
class AccountRegistrationService (
    private val accountRepository: UserAccountRepository,
    private val passwordEncoder: PasswordEncoder

){
    
    @Transactional
    fun registerAccount(
        email: String, 
        rawPassword: String, 
        hikerId: HikerId?,
        roles: Set<UserRole>
    ): UserAccount {
        val normalizedEmail = email.trim().lowercase()
        
        require(normalizedEmail.isNotBlank()) {
            "Email cannot be blank"
        }
        
        require(rawPassword.length >= 8){
            "Password must have at least 8 characters"
        }
        
        require(roles.isNotEmpty()) {
            "An account must have at least one role"
        }
        
        require(accountRepository.findByEmail(normalizedEmail) == null) {
            "An account with this email already exists"
        }
        
        val account = UserAccount(
            id = UUID.randomUUID(),
            email = normalizedEmail,
            passwordHash = passwordEncoder.encode(rawPassword)!!,
            hikerId = hikerId,
            roles = roles,
            status = AccountStatus.ACTIVE
        )
        accountRepository.save(account)
        return account
    }
    
} 