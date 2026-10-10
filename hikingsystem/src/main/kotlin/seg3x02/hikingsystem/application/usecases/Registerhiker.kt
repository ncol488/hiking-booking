package seg3x02.hikingsystem.application.usecases

interface Registerhiker {
     fun registerHiker(invitationCode: String, hikerInfo: RegisterHikerDTO)
}
