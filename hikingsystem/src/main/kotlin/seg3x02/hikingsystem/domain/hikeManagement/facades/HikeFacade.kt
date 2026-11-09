package seg3x02.hikingsystem.domain.hikeManagement.facades

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike

interface HikeFacade {
    fun searchOpenHikes(criteria: BrowseHikesDto, today: LocalDate): List<BrowseHikeResultDto>
    fun createHike(hikeInfo:CreateHikeDto): UUID
    fun closeHike(hikeId:UUID):String?
    fun cancelHike(cancelInfo:CancelHikeDto)
    fun checkDeadline(deadline: LocalDateTime, startDateTime: LocalDateTime): Boolean

    // for sign up for hike and cancel hike use cases
    fun getHikeStatus(hikeId: UUID): HikeStatus
    fun isHikeOpenOrFull(hikeId: UUID): Boolean
    fun getHikeDifficulty(hikeId: UUID): SkillLevel
    fun isOneSpotLeft(hikeId: UUID): Boolean
    fun markHikeAsFull(hikeId: UUID)
    fun markHikeAsOpen(hikeId: UUID)
    fun getHike(hikeId: UUID): Hike?
}
