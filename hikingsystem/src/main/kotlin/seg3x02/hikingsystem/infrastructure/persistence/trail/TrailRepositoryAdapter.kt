package seg3x02.hikingsystem.infrastructure.persistence.trail

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.domain.trailInformation.repositories.TrailRepository
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "trail")
class TrailJpaEntity(
    @Id
    var id: UUID,
    var name: String,
    var difficulty: String,
    @Column(name = "hiking_permitted")
    var hikingPermitted: Boolean,
    @Column(name = "open_season_start")
    var openSeasonStart: LocalDateTime?,
    @Column(name = "open_season_end")
    var openSeasonEnd: LocalDateTime?,
    @Column(name = "starting_point", length = 512)
    var startingPoint: String?,
)

interface TrailJpaRepository : JpaRepository<TrailJpaEntity, UUID> {
    fun findByHikingPermittedTrueOrderByName(): List<TrailJpaEntity>
}

@Repository
@Transactional(readOnly = true)
class TrailRepositoryAdapter(
    private val jpa: TrailJpaRepository,
) : TrailRepository {
    override fun find(id: UUID): Trail? =
        jpa.findById(id).map(::toDomain).orElse(null)

    fun findHikeable(): List<Trail> =
        jpa.findByHikingPermittedTrueOrderByName().map(::toDomain)

    @Transactional
    fun saveAll(trails: Collection<Trail>) {
        jpa.saveAllAndFlush(
            trails.map {
                TrailJpaEntity(
                    id = it.id,
                    name = it.name,
                    difficulty = it.difficulty.name,
                    hikingPermitted = it.hikingPermitted,
                    openSeasonStart = it.openSeasonStart,
                    openSeasonEnd = it.openSeasonEnd,
                    startingPoint = it.startingPoint,
                )
            },
        )
    }

    private fun toDomain(entity: TrailJpaEntity) =
        Trail(
            id = entity.id,
            name = entity.name,
            difficulty = SkillLevel.valueOf(entity.difficulty),
            hikingPermitted = entity.hikingPermitted,
            openSeasonStart = entity.openSeasonStart,
            openSeasonEnd = entity.openSeasonEnd,
            startingPoint = entity.startingPoint,
        )
}
