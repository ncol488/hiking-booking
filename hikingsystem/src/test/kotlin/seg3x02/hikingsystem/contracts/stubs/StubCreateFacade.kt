package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import java.time.LocalDateTime
import java.util.UUID

class StubCreateHikeTrailFacade : TrailFacade {
    var hikingPermitted = true
    var inOpenSeason = true
    var difficulty: SkillLevel? = SkillLevel.INTERMEDIATE   // use a value your enum has

    override fun isTrailEligible(trailId: UUID, startDateTime: LocalDateTime): Boolean =
        hikingPermitted && inOpenSeason

    override fun getTrailDifficulty(trailId: UUID): SkillLevel? = difficulty
}

class StubCreateHikeHikerFacade : HikerFacade {
    var certificationValid = true
    
    var organizerLevel: SkillLevel = SkillLevel.EXPERT

    override fun isOrganizerQualified(
        organizerId: UUID, startDateTime: LocalDateTime, difficulty: SkillLevel
    ): Boolean = certificationValid && organizerLevel >= difficulty

        
    override fun getDisplayName(hikerId: HikerId): String =
        throw UnsupportedOperationException("Organizer lookup is outside this contract")
        
    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID =
        throw UnsupportedOperationException("Register Hiker is outside this contract")
        
   override fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean =
    throw UnsupportedOperationException("Update Hiker is outside this contract")

    override fun existsHiker(hikerId: UUID): Boolean =
        throw UnsupportedOperationException("Exists Hiker is outside this contract")
}