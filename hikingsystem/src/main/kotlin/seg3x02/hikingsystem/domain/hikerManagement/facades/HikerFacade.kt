package seg3x02.hikingsystem.domain.hikerManagement.facades

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDateTime
import java.util.*

interface HikerFacade {
    fun registerHiker(hikerInfo: RegisterHikerDto): UUID
    fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean
    fun isOrganizerQualified(organizerId: UUID, startDateTime: LocalDateTime, difficulty: SkillLevel): Boolean
    fun existsHiker(hikerId: UUID): Boolean
}

