package seg3x02.hikingsystem.application.usecases

interface CreateHike {
    fun createHike(hikeInfo: HikeCreateDto): Boolean 
}
