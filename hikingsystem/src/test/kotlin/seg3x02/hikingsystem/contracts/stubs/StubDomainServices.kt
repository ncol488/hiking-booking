package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserId
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.facades.AuthenticationFacade
import seg3x02.hikingsystem.domain.authentication.factories.UserAccountFactory
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.domain.authentication.services.AuthenticationDomainService
import seg3x02.hikingsystem.domain.reporting.facades.ReportingFacade
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageReport
import java.util.UUID

class StubUserAccountFactory : UserAccountFactory {
    override fun create(
        email: String,
        passwordHash: String,
        hikerId: UUID?,
        status: AccountStatus,
        roles: Set<UserRole>,
    ) = UserAccount(UUID.randomUUID(), email, passwordHash, hikerId, status, roles)
}

class InMemoryUserAccountRepository : UserAccountRepository {
    private val accounts = mutableMapOf<UserId, UserAccount>()

    override fun save(account: UserAccount) {
        accounts[account.id] = account
    }

    override fun findById(id: UserId): UserAccount? = accounts[id]

    override fun findByEmail(email: String): UserAccount? =
        accounts.values.singleOrNull { it.email == email }
}

class StubAuthenticationFacade(
    private val repository: UserAccountRepository,
    private val domainService: AuthenticationDomainService = AuthenticationDomainService(),
) : AuthenticationFacade {
    override fun getAccount(userId: UserId): UserAccount? = repository.findById(userId)

    override fun getAccountByEmail(email: String): UserAccount? = repository.findByEmail(email)

    override fun canAuthenticate(userId: UserId): Boolean =
        getAccount(userId)?.let(domainService::canAuthenticate) == true

    override fun hasRole(userId: UserId, role: UserRole): Boolean =
        getAccount(userId)?.let { domainService.hasRole(it, role) } == true

    override fun grantRole(email: String, role: UserRole) {
        val account = repository.findByEmail(email) ?: throw IllegalArgumentException("No user account for $email")
        if (role !in account.roles) repository.save(account.withRoles(account.roles + role))
    }

    override fun revokeRole(email: String, role: UserRole) {
        val account = repository.findByEmail(email) ?: throw IllegalArgumentException("No user account for $email")
        if (role in account.roles) repository.save(account.withRoles(account.roles - role))
    }
}

class StubReportingFacade(
    private val reportFor: (TrailUsageQuery) -> TrailUsageReport,
) : ReportingFacade {
    override fun generateTrailUsageReport(query: TrailUsageQuery): TrailUsageReport =
        reportFor(query)
}
