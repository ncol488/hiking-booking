package seg3x02.hikingsystem.domain.hikeManagement.repositories
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike

import java.util.*

interface HikeRepository{
     fun save(hike: Hike): Hike
     fun find(id: UUID): Hike?
}