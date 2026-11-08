package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto

interface CancelSignUp {
    fun cancelSignUp(cancelInfo: SignUpCancelDto)

}
