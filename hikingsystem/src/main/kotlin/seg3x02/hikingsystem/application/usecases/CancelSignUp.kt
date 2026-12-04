package seg3x02.hikingsystem.application.usecases


import seg3x02.hikingsystem.application.dtos.queries.MySignUpDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import java.util.UUID

interface CancelSignUp {
     fun listMySignUps(hikerId: UUID): List<MySignUpDto>
    fun cancelSignUp(cancelInfo: SignUpCancelDto)

}
