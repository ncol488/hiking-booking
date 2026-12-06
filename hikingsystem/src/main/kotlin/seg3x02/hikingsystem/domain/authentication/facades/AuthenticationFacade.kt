package seg3x02.hikingsystem.domain.authentication.facades

import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserId
import seg3x02.hikingsystem.domain.authentication.entities.UserRole

interface AuthenticationFacade {
    fun getAccount(userId: UserId): UserAccount?
    fun getAccountByEmail(email: String): UserAccount?
    fun canAuthenticate(userId: UserId): Boolean
    fun hasRole(userId: UserId, role: UserRole): Boolean
    fun grantRole(email: String, role: UserRole)
    fun revokeRole(email: String, role: UserRole)
}
