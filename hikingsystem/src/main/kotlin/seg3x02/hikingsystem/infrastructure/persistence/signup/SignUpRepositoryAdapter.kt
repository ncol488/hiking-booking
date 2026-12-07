package seg3x02.hikingsystem.infrastructure.persistence.signup

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityManager
import jakarta.persistence.Id
import jakarta.persistence.LockModeType
import jakarta.persistence.PersistenceContext
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import seg3x02.hikingsystem.infrastructure.persistence.hike.HikeJpaEntity
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "sign_up")
class SignUpJpaEntity(
    @Id
    var id: UUID,
    @Column(name = "hike_id")
    var hikeId: UUID,
    @Column(name = "hiker_id")
    var hikerId: UUID,
    @Column(name = "sign_up_time")
    var signUpTime: LocalDateTime,
    var status: String,
) {
    @Version
    var version: Long? = null
}

interface SignUpJpaRepository : JpaRepository<SignUpJpaEntity, UUID> {
    fun findFirstByHikeIdAndStatusOrderBySignUpTimeAscIdAsc(hikeId: UUID, status: String): SignUpJpaEntity?

    fun findFirstByHikerIdAndHikeIdAndStatusIn(hikerId: UUID, hikeId: UUID, statuses: Collection<String>): SignUpJpaEntity?

    fun findByHikeIdOrderBySignUpTimeAscIdAsc(hikeId: UUID): List<SignUpJpaEntity>

    fun findByHikerIdOrderBySignUpTimeAscIdAsc(hikerId: UUID): List<SignUpJpaEntity>

    fun countByHikeIdAndStatus(hikeId: UUID, status: String): Long
}

@Repository
@Transactional(readOnly = true)
class SignUpRepositoryAdapter(
    private val jpa: SignUpJpaRepository,
) : SignUpRepository {
    @PersistenceContext
    private lateinit var entityManager: EntityManager

    @Transactional
    override fun save(signUp: SignUp) {
        val existing = jpa.findById(signUp.id).orElse(null)
        if (existing == null) {
           entityManager.find(HikeJpaEntity::class.java, signUp.hikeId, LockModeType.OPTIMISTIC_FORCE_INCREMENT)
            jpa.saveAndFlush(
                SignUpJpaEntity(
                    id = signUp.id,
                    hikeId = signUp.hikeId,
                    hikerId = signUp.hikerId,
                    signUpTime = signUp.signUpTime,
                    status = signUp.status.name,
                ),
            )
        } else {
            existing.signUpTime = signUp.signUpTime
            existing.status = signUp.status.name
            jpa.saveAndFlush(existing)
        }
    }

    override fun find(signUpId: UUID): SignUp? =
        jpa.findById(signUpId).map(::toDomain).orElse(null)

    override fun findEarliestWaitlisted(hikeId: UUID): SignUp? =
        jpa.findFirstByHikeIdAndStatusOrderBySignUpTimeAscIdAsc(hikeId, SignUpStatus.WAITLISTED.name)?.let(::toDomain)

    override fun findActiveByHikerAndHike(hikerId: UUID, hikeId: UUID): SignUp? =
        jpa.findFirstByHikerIdAndHikeIdAndStatusIn(hikerId, hikeId, ACTIVE_STATUSES)?.let(::toDomain)

    override fun findByHike(hikeId: UUID): List<SignUp> =
        jpa.findByHikeIdOrderBySignUpTimeAscIdAsc(hikeId).map(::toDomain)

    override fun findByHiker(hikerId: UUID): List<SignUp> =
        jpa.findByHikerIdOrderBySignUpTimeAscIdAsc(hikerId).map(::toDomain)

    override fun countConfirmed(hikeId: UUID): Int =
        jpa.countByHikeIdAndStatus(hikeId, SignUpStatus.CONFIRMED.name).toInt()

    private fun toDomain(entity: SignUpJpaEntity) =
        SignUp(
            id = entity.id,
            signUpTime = entity.signUpTime,
            hikerId = entity.hikerId,
            hikeId = entity.hikeId,
            status = SignUpStatus.valueOf(entity.status),
        )

    private companion object {
        val ACTIVE_STATUSES = listOf(SignUpStatus.CONFIRMED.name, SignUpStatus.WAITLISTED.name)
    }
}
