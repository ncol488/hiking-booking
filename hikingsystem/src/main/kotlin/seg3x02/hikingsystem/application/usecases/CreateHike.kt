package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import java.util.UUID

interface CreateHike {
    fun createHike(hikeInfo: CreateHikeDto): UUID
}
