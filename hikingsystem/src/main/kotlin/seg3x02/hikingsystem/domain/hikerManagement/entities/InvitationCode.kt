package seg3x02.hikingsystem.domain.hikerManagement.entities

import java.time.LocalDateTime

class InvitationCode(
    val code: String,
    val createdAt: LocalDateTime,
    active: Boolean = true,
    usedByHikerId: HikerId? = null,
    usedAt: LocalDateTime? = null,
) {
    var active: Boolean = active
        private set
    var usedByHikerId: HikerId? = usedByHikerId
        private set
    var usedAt: LocalDateTime? = usedAt
        private set

    init {
        require(code.isNotBlank()) { "An invitation code must not be blank" }
    }

    fun isUsable(): Boolean = active && usedByHikerId == null

    fun redeem(hikerId: HikerId, at: LocalDateTime) {
        check(isUsable()) { "Invitation code $code has already been used or is inactive" }
        active = false
        usedByHikerId = hikerId
        usedAt = at
    }
}
