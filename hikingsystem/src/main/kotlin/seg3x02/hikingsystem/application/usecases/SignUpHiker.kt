package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.SignUpForHikeDto

interface SignUpHiker {
    fun signUpForHike(request: SignUpForHikeDto)

}
