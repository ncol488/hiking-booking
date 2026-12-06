package seg3x02.hikingsystem.domain.authentication.facades.implementation

import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserId
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.facades.AuthenticationFacade
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.domain.authentication.services.AuthenticationDomainService

class AuthenticationFacadeImpl(
    private val accountRepository: UserAccountRepository,
    private val domainService: AuthenticationDomainService = AuthenticationDomainService(),
) : AuthenticationFacade {
    override fun getAccount(userId: UserId): UserAccount? = accountRepository.findById(userId)

    override fun getAccountByEmail(email: String): UserAccount? = accountRepository.findByEmail(email)

    override fun canAuthenticate(userId: UserId): Boolean =
        getAccount(userId)?.let(domainService::canAuthenticate) ?: false

    override fun hasRole(userId: UserId, role: UserRole): Boolean =
        getAccount(userId)?.let { domainService.hasRole(it, role) } ?: false
        
    //added to change participant to organizer by admin
    override fun grantRole(email: String, role: UserRole) {
    val account = accountRepository.findByEmail(email) ?: throw IllegalArgumentException("No user account for $email")
    if (role !in account.roles) accountRepository.save(account.withRoles(account.roles + role))
}

override fun revokeRole(email: String, role: UserRole) {
    val account = accountRepository.findByEmail(email) ?: throw IllegalArgumentException("No user account for $email")
    if (role in account.roles) accountRepository.save(account.withRoles(account.roles - role))
}
}
