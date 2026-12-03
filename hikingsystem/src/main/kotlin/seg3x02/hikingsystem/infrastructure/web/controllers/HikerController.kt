// package seg3x02.hikingsystem.infrastructure.web.controllers

// import org.springframework.security.core.annotation.AuthenticationPrincipal
// import org.springframework.transaction.annotation.Transactional
// import org.springframework.web.bind.annotation.GetMapping
// import org.springframework.web.bind.annotation.PathVariable
// import org.springframework.web.bind.annotation.PostMapping
// import org.springframework.web.bind.annotation.PutMapping
// import org.springframework.web.bind.annotation.RequestBody
// import org.springframework.web.bind.annotation.RestController
// import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
// import seg3x02.hikingsystem.application.dtos.queries.LeaderCertificationDto
// import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
// import seg3x02.hikingsystem.application.usecases.UpdateHiker
// import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
// import seg3x02.hikingsystem.infrastructure.security.UserDetailsImpl
// import java.util.UUID

// data class MembershipStatusRequest(val status: MembershipStatus)
// data class HikerLookupRequest(val email: String)   // email in the body, not the URL (URLs end up in logs)
// data class HikerLookupResponse(val hikerId: UUID)

// @RestController
// class HikerController(
//     private val updateHiker: UpdateHiker,
// ) {

//     // ---------- Hiker: own profile (ownership = the authenticated user) ----------

//     @GetMapping("/api/hikers/me")
//     fun myProfile(@AuthenticationPrincipal user: UserDetailsImpl): HikerProfileDto =
//         updateHiker.getProfile(user.requireHikerId())

//     /** Admin-only fields in the body (membership, certification, organizer level) are ignored. */
//     @PutMapping("/api/hikers/me")
//     @Transactional
//     fun updateMyProfile(
//         @AuthenticationPrincipal user: UserDetailsImpl,
//         @RequestBody profileInfo: UpdateHikerDto,
//     ): HikerProfileDto =
//         updateHiker.updateOwnProfile(user.requireHikerId(), profileInfo)

//     // ---------- Administrator (SecurityConfig: /api/admin/** -> ADMINISTRATOR) ----------

//     @PostMapping("/api/admin/hikers/lookup")
//     fun lookup(@RequestBody request: HikerLookupRequest): HikerLookupResponse =
//         HikerLookupResponse(updateHiker.findHikerIdByEmail(request.email))

//     @GetMapping("/api/admin/hikers/{hikerId}")
//     fun hikerProfile(@PathVariable hikerId: UUID): HikerProfileDto =
//         updateHiker.getProfile(hikerId)

//     @PutMapping("/api/admin/hikers/{hikerId}/membership")
//     @Transactional
//     fun updateMembership(
//         @PathVariable hikerId: UUID,
//         @RequestBody request: MembershipStatusRequest,
//     ): HikerProfileDto =
//         updateHiker.updateMembershipStatus(hikerId, request.status)

//     @PutMapping("/api/admin/hikers/{hikerId}/certification")
//     @Transactional
//     fun certify(
//         @PathVariable hikerId: UUID,
//         @RequestBody certificationInfo: LeaderCertificationDto,
//     ): HikerProfileDto =
//         updateHiker.certifyLeader(hikerId, certificationInfo)
// }
