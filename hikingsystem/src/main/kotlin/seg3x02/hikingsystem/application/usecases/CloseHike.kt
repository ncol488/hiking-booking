package seg3x02.hikingsystem.application.usecases

interface CloseHike {
    fun closeHike(hikeId:UUID): String?
    
}
