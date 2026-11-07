package seg3x02.hikingsystem.domain.hikerManagement.factories

import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker


interface HikerFactory {
    fun createHiker(hikerInfo: RegisterHikerDto): Hiker
}