package seg3x02.hikingsystem.domain.hikeManagement.facades

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface HikeFacade {
    fun searchOpenHikes(criteria: BrowseHikesDto, today: LocalDate): List<BrowseHikeResultDto>
    fun createHike(hikeInfo:CreateHikeDto): UUID
    fun closeHike(hikeId:UUID):String?
    fun cancelHike(cancelInfo:CancelHikeDto)
    fun checkDeadline(deadline: LocalDateTime, startDateTime: LocalDateTime): Boolean
}