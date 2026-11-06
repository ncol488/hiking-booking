package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.CloseHikeDto
import seg3x02.hikingsystem.application.usecases.CloseHike
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade

class CloseHikeImpl(
    private var hikeFacade: HikeFacade): CloseHike {

    override fun closeHike(request: CloseHikeDto): String? {
        return hikeFacade.closeHike(request.hikeId)
    }
}