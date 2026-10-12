package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto

interface RegisterHiker {
    fun registerHiker(hikerInfo: RegisterHikerDto)
}
