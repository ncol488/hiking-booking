package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto

interface UpdateHiker {
    fun updateHiker(hikerInfo: UpdateHikerDto): Boolean
}
