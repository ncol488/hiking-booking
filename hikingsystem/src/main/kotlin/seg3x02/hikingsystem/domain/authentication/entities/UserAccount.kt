package seg3x02.hikingsystem.domain.authentication.entities

import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId

class UserAccount(
    val id: UserId,
    val email: String,
    val passwordHash: String,
    val hikerId: HikerId?,
    val status: AccountStatus,
    roles: Set<UserRole>,
) {
    val roles: Set<UserRole> = roles.toSet()

    init {
        require(this.roles.isNotEmpty()) { "A user account must have at least one role" }
    }
    fun withRoles(newRoles: Set<UserRole>) = UserAccount(id, email, passwordHash, hikerId, status, newRoles)
}
