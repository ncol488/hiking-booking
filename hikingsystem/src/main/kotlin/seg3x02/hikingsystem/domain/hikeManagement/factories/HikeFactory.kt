package seg3x02.hikingsystem.domain.hikeManagement.factories
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike

import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import java.util.*

interface HikeFactory {
    fun createHike(hikeInfo: CreateHikeDto): Hike
}