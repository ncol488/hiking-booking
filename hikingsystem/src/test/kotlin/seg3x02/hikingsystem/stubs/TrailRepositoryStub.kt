package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.domain.trailInformation.repositories.TrailRepository
import java.util.UUID

class TrailRepositoryStub : TrailRepository {

    private val trails = mutableMapOf<UUID, Trail>()

    override fun find(id: UUID): Trail? {
        return trails[id]
    }

    fun add(trail: Trail) {
        trails[trail.id] = trail
    }

    fun clear() {
        trails.clear()
    }
}
