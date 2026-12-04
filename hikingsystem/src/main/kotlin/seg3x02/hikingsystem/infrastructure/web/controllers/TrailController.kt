package seg3x02.hikingsystem.infrastructure.web

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.infrastructure.persistence.trail.TrailJpaRepository

data class TrailSummaryResponse(
    val id: String,
    val name: String,
    val difficulty: String,
)

@RestController
@RequestMapping("/api/trails")
class TrailController(
    private val trailJpaRepository: TrailJpaRepository,
) {

    @GetMapping
    fun getAllTrails(): ResponseEntity<List<TrailSummaryResponse>> {
        val trails = trailJpaRepository.findAll()
            .sortedBy { it.name }
            .map { entity ->
                TrailSummaryResponse(
                    id = entity.id.toString(),
                    name = entity.name,
                    difficulty = entity.difficulty,
                )
            }
        return ResponseEntity.ok(trails)
    }
}