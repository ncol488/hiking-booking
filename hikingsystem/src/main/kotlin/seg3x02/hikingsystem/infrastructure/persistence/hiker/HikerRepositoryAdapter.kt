package seg3x02.hikingsystem.infrastructure.persistence.hiker

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import seg3x02.hikingsystem.domain.hikerManagement.repositories.HikerRepository
import java.util.UUID

interface HikerJpaRepository : JpaRepository<HikerJpaEntity, UUID> {
    fun findByEmail(email: String): HikerJpaEntity?
}

@Repository
@Transactional(readOnly = true)
class HikerRepositoryAdapter(
    private val jpa: HikerJpaRepository,
) : HikerRepository {
    @Transactional
    override fun save(hiker: Hiker) {
        val existing = jpa.findById(hiker.id).orElse(null)
        if (existing == null) {
            jpa.saveAndFlush(HikerMapper.newEntity(hiker))
        } else {
            HikerMapper.copyInto(hiker, existing)
            jpa.saveAndFlush(existing)
        }
    }

    override fun findById(id: UUID): Hiker? =
        jpa.findById(id).map(HikerMapper::toDomain).orElse(null)

    override fun findByEmail(email: String): Hiker? =
        jpa.findByEmail(email.trim().lowercase())?.let(HikerMapper::toDomain)
}
