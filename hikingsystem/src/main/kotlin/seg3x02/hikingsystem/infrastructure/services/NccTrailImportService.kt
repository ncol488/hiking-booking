package seg3x02.hikingsystem.infrastructure.services

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.infrastructure.persistence.trail.TrailRepositoryAdapter
import java.time.LocalDateTime
import java.util.UUID

@Service
class NccTrailImportService(
    private val trailRepository: TrailRepositoryAdapter
) {

    @EventListener(ApplicationReadyEvent::class)
    fun importTrails() {
        trailRepository.saveAll(nccTrails())
    }

    private fun nccTrails(): List<Trail> =
        listOf(
            Trail(
                id = UUID.fromString("00000000-0000-0000-0000-00000000c001"),
                name = "Pink Lake Trail",
                difficulty = SkillLevel.BEGINNER,
                hikingPermitted = true,
                openSeasonStart = null,
                openSeasonEnd = null,
                startingPoint = "Pink Lake parking lot, Gatineau Parkway"
            ),

            Trail(
                id = UUID.fromString("00000000-0000-0000-0000-00000000c002"),
                name = "Lauriault Trail",
                difficulty = SkillLevel.INTERMEDIATE,
                hikingPermitted = true,
                openSeasonStart = null,
                openSeasonEnd = null,
                startingPoint = "Mackenzie King Estate parking lot"
            ),

            Trail(
                id = UUID.fromString("00000000-0000-0000-0000-00000000c003"),
                name = "King Mountain Trail",
                difficulty = SkillLevel.INTERMEDIATE,
                hikingPermitted = true,
                openSeasonStart = null,
                openSeasonEnd = null,
                startingPoint = "Black Lake parking lot, Champlain Parkway"
            ),

            Trail(
                id = UUID.fromString("00000000-0000-0000-0000-00000000c004"),
                name = "Wolf Trail",
                difficulty = SkillLevel.EXPERT,
                hikingPermitted = true,
                openSeasonStart = null,
                openSeasonEnd = null,
                startingPoint = "Meech Lake area parking lot"
            ),

            Trail(
                id = UUID.fromString("00000000-0000-0000-0000-00000000c005"),
                name = "Luskville Falls Trail",
                difficulty = SkillLevel.EXPERT,
                hikingPermitted = true,
                openSeasonStart = LocalDateTime.of(2027, 5, 1, 0, 0),
                openSeasonEnd = LocalDateTime.of(2027, 11, 15, 23, 59, 59),
                startingPoint = "Luskville Falls picnic area parking lot, Chemin Hôtte"
            ),

            Trail(
                id = UUID.fromString("00000000-0000-0000-0000-00000000c006"),
                name = "Ski Trail 1 (skiing only)",
                difficulty = SkillLevel.BEGINNER,
                hikingPermitted = false,
                openSeasonStart = null,
                openSeasonEnd = null,
                startingPoint = "Visitor Centre, Chelsea"
            )
        )
}
