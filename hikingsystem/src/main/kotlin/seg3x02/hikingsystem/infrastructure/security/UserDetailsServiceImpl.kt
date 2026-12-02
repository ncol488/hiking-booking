package seg3x02.hikingsystem.infrastructure.security

import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.domain.authentication.services.AuthenticationDomainService
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId


@Service
class UserDetailsServiceImpl(
    private val accountRepository: UserAccountRepository,
) : UserDetailsService {
    
    private val domainService = AuthenticationDomainService()
    
    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val account = accountRepository.findByEmail(username.trim().lowercase())
            ?: throw UsernameNotFoundException("User not found with username: $username")
        return build(account)
    }
    
    private fun build(account: UserAccount): UserDetailsImpl {
        val authorities = account.roles.map { role -> SimpleGrantedAuthority("ROLE_${role.name}") }
        
        return UserDetailsImpl(
            id = account.id,
            hikerId = account.hikerId,
            username = account.email,
            password = account.passwordHash,
            enabled = domainService.canAuthenticate(account),
            authorities = authorities
        )
    }
}


