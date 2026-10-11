package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.CancelSignUpDto

interface CancelSignUp {
    fun cancelSignUp(request: CancelSignUpDto)

}
