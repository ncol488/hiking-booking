package seg3x02.hikingsystem.application.usecases

interface CancelSignUp {
    fun cancelSignUp(hikerEmail: String, hikeId: UUID)
    
}
