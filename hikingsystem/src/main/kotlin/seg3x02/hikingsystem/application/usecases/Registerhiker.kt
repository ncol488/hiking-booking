package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto

interface Registerhiker {
    fun registerHiker(hikerInfo: RegisterHikerDto)
}
