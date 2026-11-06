package seg3x02.hikingsystem.domain.hikeManagement.facades
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import java.time.LocalDateTime
import java.math.BigDecimal
import java.util.*

interface HikeFacade {
    fun createHike(hikeInfo:CreateHikeDto): UUID
    fun closeHike(hikeId:UUID):String?
    fun cancelHike(cancelInfo:CancelHikeDto)
    fun checkDeadline(deadline: LocalDateTime, startDateTime: LocalDateTime): Boolean
}