package seg3x02.hikingsystem.domain.hikeManagement.facades
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import java.math.BigDecimal
import java.util.*

interface HikeFacade {
    fun createHike(hikeInfo:CreateHikeDto): UUID
    fun closeHike(hikeId:UUID):String?
}