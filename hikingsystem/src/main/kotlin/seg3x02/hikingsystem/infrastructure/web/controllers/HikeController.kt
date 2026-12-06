package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.usecases.BrowseHikes
import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
import seg3x02.hikingsystem.application.usecases.UpdateHiker

import java.time.LocalDate
import java.util.UUID

data class HikerLookupRequest(val email: String)
data class HikerLookupResponse(val hikerId: UUID)

@RestController
class HikeController(
    private val browseHikes: BrowseHikes,
    private val updateHiker: UpdateHiker,
) {

    
    @GetMapping("/api/hikes")
    fun browse(
        @RequestParam(required = false) trail: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam(required = false) difficulty: String?,   // BEGINNER | INTERMEDIATE | EXPERT
        @AuthenticationPrincipal user: UserDetailsImpl?,      // null for visitors
    ): List<BrowseHikeResultDto> =
        browseHikes.browseHikes(
            BrowseHikesDto(
                trailName = trail?.takeIf { it.isNotBlank() },
                hikeDate = date,
                difficulty = difficulty?.takeIf { it.isNotBlank() },
                userEmail = user?.username,
                hikerId = user?.hikerId,
            ),
        )
       
    @GetMapping("/api/hikers/me")
    fun myProfile(@AuthenticationPrincipal user: UserDetailsImpl): UpdateHikerDto =
       updateHiker.getProfile(hikerIdOf(user)) 
        
    @PutMapping("/api/hikers/me")
    @Transactional
    fun updateMyProfile(
        @AuthenticationPrincipal user: UserDetailsImpl,
        @RequestBody form: UpdateHikerDto,
    ): UpdateHikerDto {
        val hikerId = hikerIdOf(user)
        val ownChanges = UpdateHikerDto(
            email = user.username,
            name = form.name,
            phone = form.phone,
            address = form.address,
            emergencyContact = form.emergencyContact,
            skillLevel = form.skillLevel,
        )
        updateHiker.updateHiker(hikerId, ownChanges)
        return updateHiker.getProfile(hikerId)
    }
        
         // Administrator updates
    @PostMapping("/api/admin/hikers/lookup")
    fun lookup(@RequestBody request: HikerLookupRequest): HikerLookupResponse =
        HikerLookupResponse(updateHiker.findHikerIdByEmail(request.email))
        
        
    @GetMapping("/api/admin/hikers/{hikerId}")
    fun hikerProfile(@PathVariable hikerId: UUID): UpdateHikerDto =
        updateHiker.getProfile(hikerId)

   
    @PutMapping("/api/admin/hikers/{hikerId}")
    @Transactional
    fun updateHikerAsAdmin(
        @PathVariable hikerId: UUID,
        @RequestBody form: UpdateHikerDto,
    ): UpdateHikerDto =
        updateHiker.updateHikerAsAdmin(hikerId, form)
    
    //Admins have no hiker profile. 
    private fun hikerIdOf(user: UserDetailsImpl): UUID =
        user.hikerId ?: throw IllegalStateException("This account has no hiker profile")
}