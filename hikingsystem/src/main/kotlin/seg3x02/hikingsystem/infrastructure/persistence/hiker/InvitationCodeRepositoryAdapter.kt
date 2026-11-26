package seg3x02.hikingsystem.infrastructure.persistence.hiker

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.hikerManagement.entities.InvitationCode
import seg3x02.hikingsystem.domain.hikerManagement.repositories.InvitationCodeRepository
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "invitation_code")
class InvitationCodeJpaEntity(
    @Id
    var code: String,
    var active: Boolean,
    @Column(name = "created_at")
    var createdAt: LocalDateTime,
    @Column(name = "used_by_hiker_id")
    var usedByHikerId: UUID?,
    @Column(name = "used_at")
    var usedAt: LocalDateTime?,
) {
    @Version
    var version: Long? = null
}

interface InvitationCodeJpaRepository : JpaRepository<InvitationCodeJpaEntity, String>

@Repository
@Transactional(readOnly = true)
class InvitationCodeRepositoryAdapter(
    private val jpa: InvitationCodeJpaRepository,
) : InvitationCodeRepository {
    @Transactional
    override fun save(invitationCode: InvitationCode) {
        val existing = jpa.findById(invitationCode.code).orElse(null)
        if (existing == null) {
            jpa.saveAndFlush(
                InvitationCodeJpaEntity(
                    code = invitationCode.code,
                    active = invitationCode.active,
                    createdAt = invitationCode.createdAt,
                    usedByHikerId = invitationCode.usedByHikerId,
                    usedAt = invitationCode.usedAt,
                ),
            )
        } else {
            existing.active = invitationCode.active
            existing.usedByHikerId = invitationCode.usedByHikerId
            existing.usedAt = invitationCode.usedAt
            jpa.saveAndFlush(existing)
        }
    }

    override fun findByCode(code: String): InvitationCode? =
        jpa.findById(code.trim()).map {
            InvitationCode(
                code = it.code,
                createdAt = it.createdAt,
                active = it.active,
                usedByHikerId = it.usedByHikerId,
                usedAt = it.usedAt,
            )
        }.orElse(null)
}
