package seg3x02.hikingsystem.application.usecases

interface UpdateHiker {
     fun updateHiker(hikerId:String, hikerInfo: hikerCreateDto):  Boolean
}
