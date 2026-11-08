package seg3x02.hikingsystem.domain.trailInformation.repositories

import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import java.util.UUID

interface TrailRepository {
    fun find(id: UUID): Trail?
}
