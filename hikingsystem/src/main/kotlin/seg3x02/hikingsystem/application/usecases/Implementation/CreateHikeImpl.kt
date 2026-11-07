package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.usecases.CreateHike
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import java.util.*

class CreateHikeImpl(
    private var trailFacade: TrailFacade,
    private var hikerFacade: HikerFacade,
    private var hikeFacade: HikeFacade): CreateHike {

    override fun createHike(hikeInfo: CreateHikeDto): UUID {
        val startDateTime = hikeInfo.startDateTime
        val deadlineOk = hikeFacade.checkDeadline(hikeInfo.registrationDeadline, startDateTime)
        val trailOk = trailFacade.isTrailEligible(hikeInfo.trailId, startDateTime)
        val difficulty = trailFacade.getTrailDifficulty(hikeInfo.trailId)
        val orgOk = difficulty != null && hikerFacade.isOrganizerQualified(
            hikeInfo.organizerId,
            startDateTime,
            difficulty
        )
        if (deadlineOk && trailOk && orgOk) {
            return hikeFacade.createHike(hikeInfo)
        }
        // the interface returns a non-null id, so a failed precondition is reported as an error
        throw IllegalArgumentException("Hike cannot be created: a precondition of createHike was not met")
    }
}

