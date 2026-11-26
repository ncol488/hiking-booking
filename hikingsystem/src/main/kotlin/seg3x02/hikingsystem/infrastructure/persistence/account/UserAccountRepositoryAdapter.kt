package seg3x02.hikingsystem.infrastructure.persistence.account

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserId
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import java.util.UUID

@Entity
@Table(name = "user_account")
class UserAccountJpaEntity(
    @Id
    var id: UUID,
    var email: String,
    @Column(name = "password_hash", length = 100)
    var passwordHash: String,
    @Column(name = "hiker_id")
    var hikerId: UUID?,
    var status: String,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_account_role", joinColumns = [JoinColumn(name = "user_account_id")])
    @Column(name = "role")
    var roles: MutableSet<String> = mutableSetOf(),
) {
    @Version
    var version: Long? = null
}

interface UserAccountJpaRepository : JpaRepository<UserAccountJpaEntity, UUID> {
    fun findByEmail(email: String): UserAccountJpaEntity?
}

@Repository
@Transactional(readOnly = true)
class UserAccountRepositoryAdapter(
    private val jpa: UserAccountJpaRepository,
) : UserAccountRepository {
    @Transactional
    override fun save(account: UserAccount) {
        val email = normalise(account.email)
        val roles = account.roles.map { it.name }.toMutableSet()
        val existing = jpa.findById(account.id).orElse(null)
        if (existing == null) {
            jpa.saveAndFlush(
                UserAccountJpaEntity(
                    id = account.id,
                    email = email,
                    passwordHash = account.passwordHash,
                    hikerId = account.hikerId,
                    status = account.status.name,
                    roles = roles,
                ),
            )
        } else {
            existing.email = email
            existing.passwordHash = account.passwordHash
            existing.hikerId = account.hikerId
            existing.status = account.status.name
            if (existing.roles != roles) {
                existing.roles.clear()
                existing.roles.addAll(roles)
            }
            jpa.saveAndFlush(existing)
        }
    }

    override fun findById(id: UserId): UserAccount? =
        jpa.findById(id).map(::toDomain).orElse(null)

    override fun findByEmail(email: String): UserAccount? =
        jpa.findByEmail(normalise(email))?.let(::toDomain)

    private fun normalise(email: String) = email.trim().lowercase()

    private fun toDomain(entity: UserAccountJpaEntity) =
        UserAccount(
            id = entity.id,
            email = entity.email,
            passwordHash = entity.passwordHash,
            hikerId = entity.hikerId,
            status = AccountStatus.valueOf(entity.status),
            roles = entity.roles.map(UserRole::valueOf).toSet(),
        )
}
