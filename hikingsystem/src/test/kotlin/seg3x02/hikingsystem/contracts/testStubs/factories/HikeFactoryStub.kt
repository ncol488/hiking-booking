package seg3x02.hikingsystem.contracts.testStubs.factories
import seg3x02.hikingsystem.domain.hikeManagement.factories.HikeFactory
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus

import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import java.util.*

class HikeFactoryStub: HikeFactory {
    
   override fun createHike(hikeInfo: CreateHikeDto): Hike{
      var hike = Hike(
        UUID.randomUUID(),
        hikeInfo.title,
        hikeInfo.description,
        hikeInfo.trailId,
        hikeInfo.organizerId, 
        hikeInfo.startDateTime,
        hikeInfo.duration,
        hikeInfo.capacity,
        hikeInfo.registrationDeadline,
        status = HikeStatus.OPEN
      ) 
      return hike
   }
    
}