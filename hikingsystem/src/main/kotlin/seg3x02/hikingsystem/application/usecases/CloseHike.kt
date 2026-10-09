package seg3x02.hikingsystem.application.usecases

import java.util.UUID

interface CloseHike {
    fun closeHike(hikeId:UUID): String?
    
}
