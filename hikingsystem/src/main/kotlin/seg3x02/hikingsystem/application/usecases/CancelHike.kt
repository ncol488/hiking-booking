package seg3x02.hikingsystem.application.usecases

import java.util.UUID

interface CancelHike {
    fun cancelHike(hikeId: UUID)
    
}
