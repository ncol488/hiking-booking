// package seg3x02.hikingsystem.infrastructure.web.controllers

// import org.springframework.http.HttpStatus
// import org.springframework.http.ResponseEntity
// import org.springframework.security.core.annotation.AuthenticationPrincipal
// import org.springframework.transaction.annotation.Transactional
// import org.springframework.web.bind.annotation.GetMapping
// import org.springframework.web.bind.annotation.PathVariable
// import org.springframework.web.bind.annotation.PostMapping
// import org.springframework.web.bind.annotation.RestController
// import seg3x02.hikingsystem.application.dtos.queries.MySignUpDto
// import seg3x02.hikingsystem.application.dtos.queries.SignUpResultDto
// import seg3x02.hikingsystem.application.usecases.CancelSignUp
// import seg3x02.hikingsystem.application.usecases.SignUpForHike
// import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
// import java.util.UUID

// @RestController
// class SignUpController(
//     private val signUpForHike: SignUpForHike,
//     private val cancelSignUp: CancelSignUp,
// ) {

//     /** Sign Up for Hike. Security: /api/hikes/{id}/sign-ups/** -> HIKER, HIKING_ORGANIZER. */
//     @PostMapping("/api/hikes/{hikeId}/sign-ups")
//     @Transactional
//     fun signUp(
//         @PathVariable hikeId: UUID,
//         @AuthenticationPrincipal user: UserDetailsImpl,
//     ): ResponseEntity<SignUpResultDto> =
//         ResponseEntity.status(HttpStatus.CREATED)
//             .body(signUpForHike.signUpForHike(user.requireHikerId(), hikeId))

//     /** Cancel Sign-Up, step 1: the hiker's own sign-ups. */
//     @GetMapping("/api/hikers/me/sign-ups")
//     fun mySignUps(@AuthenticationPrincipal user: UserDetailsImpl): List<MySignUpDto> =
//         cancelSignUp.listSignUps(user.requireHikerId())

//     /**
//      * Cancel Sign-Up, step 2. POST, not DELETE: the sign-up is kept with status CANCELLED.
//      * Ownership is checked in CancelSignUpImpl (403 if it is someone else's sign-up).
//      */
//     @PostMapping("/api/hikes/{hikeId}/sign-ups/{signUpId}/cancellation")
//     @Transactional
//     fun cancel(
//         @PathVariable hikeId: UUID,
//         @PathVariable signUpId: UUID,
//         @AuthenticationPrincipal user: UserDetailsImpl,
//     ): ResponseEntity<Void> {
//         cancelSignUp.cancelSignUp(user.requireHikerId(), hikeId, signUpId)
//         return ResponseEntity.noContent().build()
//     }
// }
