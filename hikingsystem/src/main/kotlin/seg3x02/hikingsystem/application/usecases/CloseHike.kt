package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.CloseHikeDto

interface CloseHike {
    fun closeHike(request: CloseHikeDto): String?

}
