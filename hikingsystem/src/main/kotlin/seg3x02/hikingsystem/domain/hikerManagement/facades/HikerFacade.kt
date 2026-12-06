package seg3x02.hikingsystem.domain.hikerManagement.facades

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDateTime
import java.util.*

interface HikerFacade {
    fun getSkillProfile(hikerId: HikerId): HikerSkillProfileDto
    fun getDisplayName(hikerId: HikerId): String
    fun registerHiker(hikerInfo: RegisterHikerDto): UUID
    fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean
    fun isOrganizerQualified(organizerId: UUID, startDateTime: LocalDateTime, difficulty: SkillLevel): Boolean
    fun existsHiker(hikerId: UUID): Boolean
    // for sign up for hike and cancel hike use cases
    fun isMembershipActive(hikerId: UUID): Boolean
    fun getHikerSkill(hikerId: UUID): SkillLevel
    fun getEmail(hikerId: UUID): String
    fun getProfile(hikerId: UUID): UpdateHikerDto?
    fun findIdByEmail(email: String): UUID?   //for admin to find hiker
}
