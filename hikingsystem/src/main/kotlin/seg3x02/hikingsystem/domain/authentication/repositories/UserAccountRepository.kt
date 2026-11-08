package seg3x02.hikingsystem.domain.authentication.repositories

import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserId

interface UserAccountRepository {
    fun save(account: UserAccount)
    fun findById(id: UserId): UserAccount?
    fun findByEmail(email: String): UserAccount?
}
