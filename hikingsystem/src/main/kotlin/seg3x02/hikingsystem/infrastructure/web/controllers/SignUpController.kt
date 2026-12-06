package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.application.dtos.queries.MySignUpDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpResultDto
import seg3x02.hikingsystem.application.usecases.CancelSignUp
import seg3x02.hikingsystem.application.usecases.SignUpForHike
import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
import org.springframework.web.bind.annotation.ExceptionHandler
import java.util.UUID

//a hiker can only sign up / list / cancel for themselves
@RestController
class SignUpController(
    private val signUpForHike: SignUpForHike,
    private val cancelSignUp: CancelSignUp,
) {

    @PostMapping("/api/hikes/{hikeId}/sign-ups")
    fun signUp(
        @PathVariable hikeId: UUID,
        @AuthenticationPrincipal user: UserDetailsImpl,
    ): ResponseEntity<SignUpResultDto> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(signUpForHike.signUpForHike(SignUpCreateDto(hikerId = hikerIdOf(user), hikeId = hikeId)))

 // Cancel Sign-Up, step 1: my active sign-ups. 
    @GetMapping("/api/hikers/me/sign-ups")
    fun mySignUps(@AuthenticationPrincipal user: UserDetailsImpl): List<MySignUpDto> =
        cancelSignUp.listMySignUps(hikerIdOf(user))
        
    
// POST, not DELETE: the sign-up is kept with status CANCELLED. 
    @PostMapping("/api/hikes/{hikeId}/sign-ups/{signUpId}/cancellation")
    fun cancel(
        @PathVariable hikeId: UUID,
        @PathVariable signUpId: UUID,
        @AuthenticationPrincipal user: UserDetailsImpl,
    ): ResponseEntity<Void> {
        cancelSignUp.cancelSignUp(SignUpCancelDto(signUpId = signUpId, hikerId = hikerIdOf(user), hikeId = hikeId))
        return ResponseEntity.noContent().build()
    }

    // The use cases report a failed precondition (already signed up, hike closed, skill too low, not your sign-up...)
    // with IllegalArgumentException/IllegalStateException; return their message to the UI instead of a bare 500.
    @ExceptionHandler(IllegalArgumentException::class, IllegalStateException::class)
    fun handleInvalidSignUp(ex: RuntimeException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(ex.message ?: "The request could not be completed."))

    private fun hikerIdOf(user: UserDetailsImpl): UUID =
        user.hikerId ?: throw IllegalStateException("This account has no hiker profile")
}
