package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.usecases.BrowseHikes
import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
import java.time.LocalDate
import java.util.UUID

@RestController
class HikeController(
    private val browseHikes: BrowseHikes,
) {

    /**
     * Browse Hikes. Public (permitAll in SecurityConfig).
     * The viewer's email and hiker id come from the authenticated user, never from the request,
     */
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
        
}