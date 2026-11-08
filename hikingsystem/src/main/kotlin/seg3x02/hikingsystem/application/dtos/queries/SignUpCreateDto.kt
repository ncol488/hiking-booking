package seg3x02.hikingsystem.application.dtos.queries
import java.util.UUID

data class SignUpCreateDto(
    val hikerId: UUID,
    val hikeId: UUID
)
