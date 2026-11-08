package seg3x02.hikingsystem.domain.authentication.services

import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserRole

class AuthenticationDomainService {
    fun canAuthenticate(account: UserAccount): Boolean =
        account.status == AccountStatus.ACTIVE

    fun hasRole(account: UserAccount, role: UserRole): Boolean =
        role in account.roles
}
