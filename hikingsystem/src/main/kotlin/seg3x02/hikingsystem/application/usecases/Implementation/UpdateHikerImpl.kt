package seg3x02.hikingsystem.application.usecases.Implementation

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.usecases.RegisterHiker
import seg3x02.hikingsystem.application.usecases.UpdateHiker
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade

class UpdateHikerImpl(
    private var hikerFacade: HikerFacade): UpdateHiker {
    override fun updateHiker(hikerInfo: UpdateHikerDto): Boolean {
        TODO("Not yet implemented")
    }
}