package seg3x02.hikingsystem.application.dtos.queries

import java.util.UUID

data class SignUpForHikeDto(
    val hikerEmail: String,
    val hikeId: UUID,
)

data class CancelSignUpDto(
    val hikerEmail: String,
    val hikeId: UUID,
)
