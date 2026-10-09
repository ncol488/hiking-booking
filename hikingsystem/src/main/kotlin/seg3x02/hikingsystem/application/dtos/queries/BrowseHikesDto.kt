package seg3x02.hikingsystem.application.dtos.queries

import java.time.LocalDate

data class BrowseHikesDto(
    val trailName: String? = null,
    val hikeDate: LocalDate? = null,
    val difficulty: String? = null,
    val userEmail: String? = null,
)
