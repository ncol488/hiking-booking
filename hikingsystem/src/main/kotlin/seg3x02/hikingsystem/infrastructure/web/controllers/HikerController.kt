package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.usecases.UpdateHiker
import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
import java.util.UUID

data class HikerLookupRequest(val email: String)
data class HikerLookupResponse(val hikerId: UUID)

/**
 * Update Hiker. A hiker reads and edits only their own profile (the hiker id comes from the signed-in user);
 * administrators use the /api/admin/hikers endpoints, which SecurityConfig restricts to ADMINISTRATOR.
 * Transactions are handled by the use case wrapper in DomainConfig.
 */
@RestController
class HikerController(
    private val updateHiker: UpdateHiker,
) {

    @GetMapping("/api/hikers/me")
    fun myProfile(@AuthenticationPrincipal user: UserDetailsImpl): UpdateHikerDto =
        updateHiker.getProfile(hikerIdOf(user))

    @PutMapping("/api/hikers/me")
    fun updateMyProfile(
        @AuthenticationPrincipal user: UserDetailsImpl,
        @RequestBody form: UpdateHikerDto,
    ): UpdateHikerDto {
        val hikerId = hikerIdOf(user)
        // Only personal details are taken from the form; membership, certification and organizer level are admin-only.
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

    @PostMapping("/api/admin/hikers/lookup")
    fun lookup(@RequestBody request: HikerLookupRequest): HikerLookupResponse =
        HikerLookupResponse(updateHiker.findHikerIdByEmail(request.email))

    @GetMapping("/api/admin/hikers/{hikerId}")
    fun hikerProfile(@PathVariable hikerId: UUID): UpdateHikerDto =
        updateHiker.getProfile(hikerId)

    @PutMapping("/api/admin/hikers/{hikerId}")
    fun updateHikerAsAdmin(
        @PathVariable hikerId: UUID,
        @RequestBody form: UpdateHikerDto,
    ): UpdateHikerDto =
        updateHiker.updateHikerAsAdmin(hikerId, form)

    @ExceptionHandler(IllegalArgumentException::class, IllegalStateException::class)
    fun handleInvalidRequest(ex: RuntimeException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(ex.message ?: "The request could not be completed."))

    // Administrator accounts have no hiker profile.
    private fun hikerIdOf(user: UserDetailsImpl): UUID =
        user.hikerId ?: throw IllegalStateException("This account has no hiker profile")
}
