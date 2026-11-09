package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto

interface SignUpForHike {
    fun signUpForHike(signUpInfo: SignUpCreateDto)
}
