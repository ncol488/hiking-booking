package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto

interface CancelHike {
    fun cancelHike(request: CancelHikeDto)

}
