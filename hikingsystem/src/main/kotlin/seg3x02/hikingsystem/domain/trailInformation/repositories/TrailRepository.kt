package seg3x02.hikingsystem.domain.trailInformation.repositories

import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.domain.trailInformation.entities.TrailId

interface TrailRepository {
    fun findById(trailId: TrailId): Trail?
    fun findAll(): List<Trail>
}
