package seg3x02.hikingsystem.application.dtos.queries

import java.util.UUID

data class CancelHikeDto(
    val hikeId: UUID,
    val userId: UUID,
    val reason: String
)
