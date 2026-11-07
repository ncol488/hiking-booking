package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import java.util.UUID

interface RegisterHiker {
    fun registerHiker(hikerInfo: RegisterHikerDto): UUID
}
