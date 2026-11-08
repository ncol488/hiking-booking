package seg3x02.hikingsystem.domain.notification.factories

import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.notification.entities.SignUp


interface SignUpFactory {
    fun createSignUp(signUpInfo: SignUpCreateDto): SignUp
}