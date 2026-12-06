package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import java.util.*

interface UpdateHiker {
    fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean
    fun getProfile(hikerId: UUID): UpdateHikerDto
    fun findHikerIdByEmail(email: String): UUID
    fun updateHikerAsAdmin(hikerId: UUID, adminInfo: UpdateHikerDto): UpdateHikerDto
}
