package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
import seg3x02.hikingsystem.infrastructure.services.HikerRegistrationService
import seg3x02.hikingsystem.infrastructure.web.forms.RegisterHikerForm
import java.util.UUID

data class CurrentUserResponse(
    val email: String,
    val roles: List<String>,
    val hikerId: HikerId?,
)

data class RegisteredHikerResponse(
    val hikerId: UUID
)

data class ErrorResponse(
    val message: String
)

@RestController
class AuthController(
    private val hikerRegistrationService: HikerRegistrationService
) {

    @PostMapping("/api/hikers/register")
    fun registerHiker(@RequestBody form: RegisterHikerForm): ResponseEntity<Any> =
        try {
            val hikerId = hikerRegistrationService.register(form.toDto(), form.password)
            ResponseEntity.status(HttpStatus.CREATED).body(RegisteredHikerResponse(hikerId))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(ErrorResponse(e.message ?: "Invalid registration"))
        } catch (e: IllegalStateException) {
            ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse(e.message ?: "Conflict during registration"))
        }
    
        @GetMapping("/api/auth/me")
        fun me(@AuthenticationPrincipal user: UserDetailsImpl) = CurrentUserResponse(
            email = user.username, 
            roles = user.authorities.mapNotNull { it.authority?.removePrefix("ROLE_") },
            hikerId = user.hikerId
        )
}