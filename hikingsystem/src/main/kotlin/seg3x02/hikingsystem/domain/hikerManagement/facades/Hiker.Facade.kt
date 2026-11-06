package seg3x02.hikingsystem.domain.hikerManagement.facades

import java.time.LocalDateTime
import java.util.UUID

interface HikerFacade {
    fun isOrganizerQualified(organizerId: UUID, startDateTime: LocalDateTime, difficulty: String): Boolean
}