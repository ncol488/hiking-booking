package seg3x02.hikingsystem.domain.authentication.factories

import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId

interface UserAccountFactory {
    fun create(
        email: String,
        passwordHash: String,
        hikerId: HikerId?,
        status: AccountStatus,
        roles: Set<UserRole>,
    ): UserAccount
}
