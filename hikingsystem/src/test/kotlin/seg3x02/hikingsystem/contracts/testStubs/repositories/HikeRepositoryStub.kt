package seg3x02.hikingsystem.contracts.testStubs.repositories

import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import java.util.*
import kotlin.collections.HashMap
 
class HikeRepositoryStub : HikeRepository {
   private val hikes:MutableMap <UUID, Hike> = HashMap()
 
    override fun save(hike: Hike): Hike {
        hikes[hike.id] = hike
        return hike
    }
 
    override fun find(id: UUID): Hike? = hikes[id]
}