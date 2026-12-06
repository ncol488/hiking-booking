package seg3x02.hikingsystem.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.infrastructure.persistence.trail.TrailRepositoryAdapter
import tools.jackson.databind.json.JsonMapper
import java.time.LocalDateTime
import java.util.UUID

@Service
class NccTrailImportService(
    private val trailRepository: TrailRepositoryAdapter,
    private val jsonMapper: JsonMapper
) {

    private val logger = LoggerFactory.getLogger(NccTrailImportService::class.java)

    @EventListener(ApplicationReadyEvent::class)
    fun importTrails() {
        try {
            val resource = ClassPathResource("ncc/trails.json")

            val replicatedTrails = jsonMapper.readValue(
                resource.inputStream,
                Array<NccTrailRecord>::class.java
            )

            val trails = replicatedTrails.map { record ->
                Trail(
                    id = UUID.fromString(record.id),
                    name = record.name,
                    difficulty = SkillLevel.valueOf(record.difficulty),
                    hikingPermitted = record.hikingPermitted,
                    openSeasonStart = record.openSeasonStart?.let(LocalDateTime::parse),
                    openSeasonEnd = record.openSeasonEnd?.let(LocalDateTime::parse),
                    startingPoint = record.startingPoint
                )
            }

            trailRepository.saveAll(trails)

            logger.info(
                "Imported {} trails from replicated NCC data",
                trails.size
            )
        } catch (exception: Exception) {
            logger.warn(
                "Unable to import replicated NCC trail data: {}",
                exception.message
            )
        }
    }
}

data class NccTrailRecord(
    val id: String,
    val name: String,
    val difficulty: String,
    val hikingPermitted: Boolean,
    val openSeasonStart: String?,
    val openSeasonEnd: String?,
    val startingPoint: String?
)
