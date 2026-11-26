package seg3x02.hikingsystem.domain.hikerManagement.repositories

import seg3x02.hikingsystem.domain.hikerManagement.entities.InvitationCode

interface InvitationCodeRepository {
    fun save(invitationCode: InvitationCode)
    fun findByCode(code: String): InvitationCode?
}
